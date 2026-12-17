package com.permissionguard.app

import android.app.Application
import com.permissionguard.app.data.device.DevicePackageDataSource
import com.permissionguard.app.data.repository.ScanRepository
import com.permissionguard.app.data.storage.LocalScanStorage
import com.permissionguard.app.data.threat.StubThreatIntelligenceAdapter
import com.permissionguard.app.domain.rules.RiskAssessmentEngine

/**
 * Application entry point holding lightweight manual dependencies
 * aligned with the SRS §8 layered architecture.
 */
class PermissionGuardApp : Application() {

    lateinit var scanRepository: ScanRepository
        private set

    lateinit var localStorage: LocalScanStorage
        private set

    override fun onCreate() {
        super.onCreate()
        localStorage = LocalScanStorage(applicationContext)
        val deviceDataSource = DevicePackageDataSource(applicationContext)
        val threatAdapter = StubThreatIntelligenceAdapter()
        val assessmentEngine = RiskAssessmentEngine()

        scanRepository = ScanRepository(
            deviceDataSource = deviceDataSource,
            assessmentEngine = assessmentEngine,
            threatAdapter = threatAdapter,
            localStorage = localStorage
        )
    }
}
