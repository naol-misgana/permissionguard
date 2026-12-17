package com.permissionguard.app.data.repository

import com.permissionguard.app.data.device.DevicePackageDataSource
import com.permissionguard.app.data.storage.LocalScanStorage
import com.permissionguard.app.data.storage.ScanHistoryEntry
import com.permissionguard.app.data.threat.ThreatIntelligenceAdapter
import com.permissionguard.app.data.threat.ThreatLookupResult
import com.permissionguard.app.domain.model.AppRecord
import com.permissionguard.app.domain.model.RiskAssessment
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.domain.model.ThreatLookupStatus
import com.permissionguard.app.domain.rules.RiskAssessmentEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

data class AssessedApp(
    val app: AppRecord,
    val assessment: RiskAssessment
)

/** The three visible stages of a local device scan. */
enum class ScanPhase {
    IDLE,
    DISCOVERY,
    PERMISSION_EXPOSURE,
    SIGNATURE_MATCH,
    COMPLETE
}

data class ScanProgress(
    val phase: ScanPhase = ScanPhase.IDLE,
    val totalApps: Int = 0,
    val completedApps: Int = 0,
    val currentPackage: String = "",
    val fraction: Float = 0f,
    val needsReviewCount: Int = 0,
    val knownThreatCount: Int = 0,
    val startedAtMs: Long = 0L
)

data class ScanSnapshot(
    val isScanning: Boolean = false,
    val lastScanMs: Long? = null,
    val visibilityNote: String = "",
    val apps: List<AssessedApp> = emptyList(),
    val errorMessage: String? = null,
    val progress: ScanProgress = ScanProgress()
)

/**
 * Coordinates the SRS §8.1 data flow:
 * 1. Discover visible packages & permissions
 * 2. Run local rule-based analysis
 * 3. Optionally run minimized threat-intelligence lookup
 * 4. Combine results & record optional local scan history
 *
 * Progress is published as each real app is assessed so the Device Scan screen can
 * show live counts. A small pacing delay keeps those progress updates readable.
 */
class ScanRepository(
    private val deviceDataSource: DevicePackageDataSource,
    private val assessmentEngine: RiskAssessmentEngine,
    private val threatAdapter: ThreatIntelligenceAdapter,
    private val localStorage: LocalScanStorage
) {

    private val _snapshot = MutableStateFlow(ScanSnapshot())
    val snapshot: StateFlow<ScanSnapshot> = _snapshot.asStateFlow()

    private val scanToken = AtomicLong(0L)
    private var lastCompletedSnapshot: ScanSnapshot? = null

    suspend fun runScan() {
        if (_snapshot.value.isScanning) return

        val token = scanToken.incrementAndGet()
        val previous = lastCompletedSnapshot ?: _snapshot.value.copy(
            isScanning = false,
            progress = ScanProgress()
        )
        val startedAtMs = System.currentTimeMillis()
        _snapshot.value = previous.copy(
            isScanning = true,
            errorMessage = null,
            progress = ScanProgress(
                phase = ScanPhase.DISCOVERY,
                fraction = 0.02f,
                startedAtMs = startedAtMs
            )
        )

        try {
            val settings = localStorage.settings.value

            val deviceOutput = withContext(Dispatchers.IO) {
                deviceDataSource.loadInstalledApps(includeSystemApps = settings.includeSystemApps)
            }
            val discoveryPauseMs = 650L
            if (token != scanToken.get()) return
            delay(discoveryPauseMs)

            val apps = deviceOutput.apps
            val total = apps.size
            val exposureCount = if (total <= 1) total else (total * 0.8f).toInt().coerceIn(1, total - 1)
            val signatureCount = total - exposureCount
            val gradedAtMs = System.currentTimeMillis()
            val perAppDelayMs = if (total == 0) 0L else (4200L / total).coerceIn(14L, 110L)

            val assessedApps = ArrayList<AssessedApp>(total)
            var needsReview = 0
            var knownThreats = 0

            if (total > 0) {
                updateProgress(token) {
                    it.copy(
                        phase = ScanPhase.PERMISSION_EXPOSURE,
                        totalApps = total,
                        completedApps = 0,
                        currentPackage = apps.first().packageName,
                        fraction = 0.06f
                    )
                }
            } else {
                updateProgress(token) {
                    it.copy(phase = ScanPhase.SIGNATURE_MATCH, fraction = 0.82f)
                }
                delay(350)
            }

            // Stage 2: permission exposure and purpose-relevance checks.
            for (index in 0 until exposureCount) {
                val app = apps[index]
                updateProgress(token) {
                    it.copy(
                        phase = ScanPhase.PERMISSION_EXPOSURE,
                        currentPackage = app.packageName
                    )
                }

                val item = assessApp(app, settings, gradedAtMs)
                assessedApps.add(item)
                if (item.assessment.classification == RiskClassification.NEEDS_REVIEW) needsReview++
                if (item.assessment.classification == RiskClassification.KNOWN_THREAT) knownThreats++

                val done = index + 1
                updateProgress(token) {
                    it.copy(
                        completedApps = done,
                        currentPackage = app.packageName,
                        fraction = 0.06f + 0.74f * (done.toFloat() / total),
                        needsReviewCount = needsReview,
                        knownThreatCount = knownThreats
                    )
                }
                delay(perAppDelayMs)
            }

            // Stage 3: local rule/signature matching over the remaining apps.
            if (total > 0) {
                updateProgress(token) {
                    it.copy(
                        phase = ScanPhase.SIGNATURE_MATCH,
                        currentPackage = apps[exposureCount.coerceAtMost(total - 1)].packageName,
                        fraction = 0.80f
                    )
                }
                delay(320)
            }

            for (index in exposureCount until total) {
                val app = apps[index]
                updateProgress(token) {
                    it.copy(
                        phase = ScanPhase.SIGNATURE_MATCH,
                        currentPackage = app.packageName
                    )
                }

                val item = assessApp(app, settings, gradedAtMs)
                assessedApps.add(item)
                if (item.assessment.classification == RiskClassification.NEEDS_REVIEW) needsReview++
                if (item.assessment.classification == RiskClassification.KNOWN_THREAT) knownThreats++

                val done = index + 1
                val signatureDone = index - exposureCount + 1
                updateProgress(token) {
                    it.copy(
                        completedApps = done,
                        currentPackage = app.packageName,
                        fraction = 0.80f + 0.18f * (signatureDone.toFloat() / signatureCount.coerceAtLeast(1)),
                        needsReviewCount = needsReview,
                        knownThreatCount = knownThreats
                    )
                }
                delay(perAppDelayMs)
            }

            if (token != scanToken.get()) return
            delay(180)

            val nowMs = System.currentTimeMillis()
            localStorage.recordScan(
                ScanHistoryEntry(
                    timestampMs = nowMs,
                    totalApps = assessedApps.size,
                    needsReviewCount = needsReview,
                    knownThreatCount = knownThreats,
                    unknownCount = assessedApps.count {
                        it.assessment.classification == RiskClassification.UNKNOWN_INSUFFICIENT_DATA
                    }
                )
            )

            val completed = ScanSnapshot(
                isScanning = false,
                lastScanMs = nowMs,
                visibilityNote = deviceOutput.visibilityNote,
                apps = assessedApps,
                errorMessage = null,
                progress = ScanProgress(
                    phase = ScanPhase.COMPLETE,
                    totalApps = assessedApps.size,
                    completedApps = assessedApps.size,
                    fraction = 1f,
                    needsReviewCount = needsReview,
                    knownThreatCount = knownThreats,
                    startedAtMs = startedAtMs
                )
            )
            lastCompletedSnapshot = completed
            if (token == scanToken.get()) {
                _snapshot.value = completed
            }
        } catch (e: CancellationException) {
            if (token == scanToken.get()) {
                _snapshot.value = (lastCompletedSnapshot ?: previous).copy(
                    isScanning = false,
                    errorMessage = null,
                    progress = ScanProgress()
                )
            }
            throw e
        } catch (e: Exception) {
            if (token == scanToken.get()) {
                _snapshot.value = previous.copy(
                    isScanning = false,
                    progress = ScanProgress(),
                    errorMessage = "Scan could not complete: ${e.localizedMessage ?: "Unknown error"}"
                )
            }
        }
    }

    /** Stops an active scan and returns to the last completed results. */
    fun cancelScan() {
        scanToken.incrementAndGet()
        val fallback = lastCompletedSnapshot ?: ScanSnapshot()
        _snapshot.value = fallback.copy(isScanning = false, errorMessage = null, progress = ScanProgress())
    }

    fun resetToIdle() {
        if (_snapshot.value.isScanning) return
        _snapshot.value = _snapshot.value.copy(progress = ScanProgress())
    }

    fun findApp(packageName: String): AssessedApp? =
        _snapshot.value.apps.firstOrNull { it.app.packageName == packageName }

    private fun updateProgress(token: Long, transform: (ScanProgress) -> ScanProgress) {
        _snapshot.update { current ->
            if (token != scanToken.get() || !current.isScanning) {
                current
            } else {
                current.copy(progress = transform(current.progress))
            }
        }
    }

    private suspend fun assessApp(
        app: AppRecord,
        settings: com.permissionguard.app.data.storage.UserPrivacySettings,
        nowMs: Long
    ): AssessedApp {
        val assessment = if (settings.threatLookupEnabled) {
            val sha256 = withContext(Dispatchers.IO) {
                deviceDataSource.computeLocalApkSha256(app.packageName)
            }
            when (val lookup = threatAdapter.lookup(app.packageName, sha256)) {
                is ThreatLookupResult.Success -> assessmentEngine.assess(
                    app = app,
                    threatMatch = lookup.match,
                    threatLookupStatus = ThreatLookupStatus.COMPLETED,
                    nowMs = nowMs
                )
                is ThreatLookupResult.Unavailable -> assessmentEngine.assess(
                    app = app,
                    threatMatch = null,
                    threatLookupStatus = ThreatLookupStatus.UNAVAILABLE_OR_FAILED,
                    nowMs = nowMs
                )
            }
        } else {
            assessmentEngine.assess(
                app = app,
                threatMatch = null,
                threatLookupStatus = ThreatLookupStatus.DISABLED_BY_USER,
                nowMs = nowMs
            )
        }
        return AssessedApp(app = app, assessment = assessment)
    }
}
