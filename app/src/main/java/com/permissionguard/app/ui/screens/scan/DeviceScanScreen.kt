package com.permissionguard.app.ui.screens.scan

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.repository.ScanPhase
import com.permissionguard.app.data.repository.ScanProgress
import com.permissionguard.app.data.repository.ScanSnapshot
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.IconTile
import com.permissionguard.app.ui.components.LocalBadge
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoBody
import com.permissionguard.app.ui.theme.MonoCaption
import com.permissionguard.app.ui.theme.MonoDisplay
import com.permissionguard.app.ui.theme.MonoLabel
import com.permissionguard.app.ui.theme.MonoMetric
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class StageState { DONE, SCANNING, QUEUED }

/**
 * Screen 2 — Device Scan.
 * A focused, full-screen task flow with no bottom navigation bar.
 */
@Composable
fun DeviceScanScreen(
    snapshot: ScanSnapshot,
    onBack: () -> Unit,
    onCancelScan: () -> Unit,
    onRetryScan: () -> Unit,
    onViewResults: () -> Unit
) {
    BackHandler(onBack = onBack)

    val progress = snapshot.progress
    val hasError = snapshot.errorMessage != null && !snapshot.isScanning
    val isComplete = progress.phase == ScanPhase.COMPLETE && !snapshot.isScanning

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GuardColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        ScanTopBar(onBack = onBack)
        Spacer(Modifier.height(4.dp))

        if (hasError) {
            ScanErrorContent(
                message = snapshot.errorMessage.orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(4.dp))
                RadarPanel(
                    fraction = progress.fraction.coerceIn(0f, 1f),
                    active = !isComplete,
                    complete = isComplete,
                    modifier = Modifier.size(238.dp)
                )
                Spacer(Modifier.height(6.dp))
                ScanStatusBlock(
                    progress = progress,
                    isComplete = isComplete
                )
                Spacer(Modifier.height(12.dp))
                StageChecklist(
                    phase = progress.phase,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                MiniCounters(progress = progress)
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
        ScanActionButton(
            hasError = hasError,
            isComplete = isComplete,
            onCancelScan = onCancelScan,
            onRetryScan = onRetryScan,
            onViewResults = onViewResults
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ScanTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            color = GuardColors.SurfaceRaised,
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.dp, GuardColors.HairlineSoft),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = GuardColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = "Device Scan",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp),
            color = GuardColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        LocalBadge()
    }
}

@Composable
private fun RadarPanel(
    fraction: Float,
    active: Boolean,
    complete: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val sweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarSweep"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarPulse"
    )
    val sweepAngle = if (active) sweep else 32f
    val percent = (fraction * 100f).roundToInt().coerceIn(0, 100)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension / 2f - 4.dp.toPx()
            val hairline = GuardColors.Hairline
            val teal = GuardColors.Teal
            val coreRadius = maxRadius * 0.43f
            val progressRadius = maxRadius * 0.51f

            // Soft teal glow behind the whole radar.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(teal.copy(alpha = 0.10f), Color.Transparent),
                    center = center,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = center
            )

            // Concentric rings.
            listOf(0.68f, 0.86f, 1f).forEach { factor ->
                drawCircle(
                    color = if (factor == 1f) hairline.copy(alpha = 0.95f) else hairline.copy(alpha = 0.62f),
                    radius = maxRadius * factor,
                    center = center,
                    style = Stroke(width = if (factor == 1f) 1.2.dp.toPx() else 1.dp.toPx())
                )
            }

            // Crosshairs.
            drawLine(
                color = hairline.copy(alpha = 0.5f),
                start = Offset(center.x - maxRadius * 0.68f, center.y),
                end = Offset(center.x + maxRadius * 0.68f, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = hairline.copy(alpha = 0.5f),
                start = Offset(center.x, center.y - maxRadius * 0.68f),
                end = Offset(center.x, center.y + maxRadius * 0.68f),
                strokeWidth = 1.dp.toPx()
            )

            // Tick marks around the outer ring.
            for (i in 0 until 36) {
                val angle = Math.toRadians(i * 10.0)
                val inner = maxRadius - (if (i % 9 == 0) 7.dp else 3.5.dp).toPx()
                drawLine(
                    color = hairline.copy(alpha = if (i % 9 == 0) 0.95f else 0.55f),
                    start = Offset(
                        center.x + cos(angle).toFloat() * inner,
                        center.y + sin(angle).toFloat() * inner
                    ),
                    end = Offset(
                        center.x + cos(angle).toFloat() * maxRadius,
                        center.y + sin(angle).toFloat() * maxRadius
                    ),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Rotating teal sweep wedge, with a bright leading edge.
            if (active) {
                val sweepWidth = 82f
                val wedge = Path().apply {
                    moveTo(center.x, center.y)
                    arcTo(
                        rect = Rect(
                            left = center.x - maxRadius * 0.86f,
                            top = center.y - maxRadius * 0.86f,
                            right = center.x + maxRadius * 0.86f,
                            bottom = center.y + maxRadius * 0.86f
                        ),
                        startAngleDegrees = -sweepWidth,
                        sweepAngleDegrees = sweepWidth,
                        forceMoveTo = false
                    )
                    close()
                }
                rotate(degrees = sweepAngle, pivot = center) {
                    drawPath(
                        path = wedge,
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.76f to Color.Transparent,
                            0.90f to teal.copy(alpha = 0.10f),
                            0.98f to teal.copy(alpha = 0.32f),
                            1.0f to teal.copy(alpha = 0.46f),
                            center = center
                        )
                    )
                    drawLine(
                        color = teal.copy(alpha = 0.92f),
                        start = center,
                        end = Offset(center.x + maxRadius * 0.86f, center.y),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Core disc and progress arc.
            drawCircle(color = GuardColors.Background, radius = coreRadius, center = center)
            drawCircle(
                color = hairline.copy(alpha = 0.9f),
                radius = coreRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = hairline.copy(alpha = 0.65f),
                radius = progressRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            if (fraction > 0.001f) {
                val sweeps = 360f * fraction
                val arcTopLeft = Offset(center.x - progressRadius, center.y - progressRadius)
                val arcSize = Size(progressRadius * 2f, progressRadius * 2f)
                drawArc(
                    color = teal.copy(alpha = 0.18f),
                    startAngle = -90f,
                    sweepAngle = sweeps,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(GuardColors.Azure, teal, GuardColors.Azure),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = sweeps,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Pulsing blips placed between the core ring and outer ring.
            val blips = listOf(
                Triple(34.0, 0.74f, 0f),
                Triple(146.0, 0.90f, 1f),
                Triple(228.0, 0.73f, 2f),
                Triple(300.0, 0.83f, 3f),
                Triple(96.0, 0.92f, 4f)
            )
            blips.forEachIndexed { index, (angleDeg, radiusFactor, _) ->
                val angle = angleDeg * PI / 180.0
                val position = Offset(
                    center.x + cos(angle).toFloat() * maxRadius * radiusFactor,
                    center.y + sin(angle).toFloat() * maxRadius * radiusFactor
                )
                if (active) {
                    val localPulse = (pulse + index * 0.23f) % 1f
                    drawCircle(
                        color = teal.copy(alpha = (1f - localPulse) * 0.34f),
                        radius = (4.dp + 8.dp * localPulse).toPx(),
                        center = position
                    )
                }
                drawCircle(
                    color = if (index % 2 == 0) teal else GuardColors.AzureSoft,
                    radius = if (complete) 3.2.dp.toPx() else 2.6.dp.toPx(),
                    center = position
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MonoDisplay.copy(fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-1.2).sp),
                color = GuardColors.TextPrimary,
                maxLines = 1
            )
            Text(
                text = if (complete) "COMPLETE" else "SCANNING",
                style = MonoCaption.copy(fontSize = 9.5.sp, lineHeight = 12.sp, letterSpacing = 1.2.sp),
                color = if (complete) GuardColors.Teal else GuardColors.AzureSoft,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ScanStatusBlock(
    progress: ScanProgress,
    isComplete: Boolean
) {
    val completed = progress.completedApps
    val total = progress.totalApps
    val remaining = (total - completed).coerceAtLeast(0)
    val animatedFraction by animateFloatAsState(
        targetValue = progress.fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "scanProgress"
    )

    val etaLabel = when {
        isComplete -> "Done"
        total == 0 || completed == 0 -> "Estimating time…"
        remaining == 0 -> "Finishing…"
        else -> {
            val elapsed = (System.currentTimeMillis() - progress.startedAtMs).coerceAtLeast(1L)
            val remainingMs = (elapsed.toDouble() / completed * remaining).toLong()
                .coerceAtLeast(remaining * 14L)
            "~${formatEta(remainingMs)} left"
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isComplete) "Scan complete" else "Scanning installed packages…",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 23.sp),
            color = GuardColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = when {
                isComplete -> "Results are ready to review"
                progress.currentPackage.isNotBlank() -> progress.currentPackage
                progress.phase == ScanPhase.DISCOVERY || progress.phase == ScanPhase.IDLE ->
                    "Reading installed package list…"
                else -> "Preparing local checks…"
            },
            style = MonoBody.copy(fontSize = 12.sp, lineHeight = 17.sp),
            color = if (isComplete) GuardColors.Teal else GuardColors.AzureSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(11.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(GuardColors.SurfaceHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(GuardColors.Azure, GuardColors.Teal)))
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (total > 0) "$completed / $total apps" else "0 / — apps",
                style = MonoLabel,
                color = GuardColors.TextSecondary,
                maxLines = 1
            )
            Text(
                text = etaLabel,
                style = MonoCaption,
                color = GuardColors.TextMuted,
                maxLines = 1
            )
        }
    }
}

private fun formatEta(remainingMs: Long): String {
    val seconds = ceil(remainingMs / 1000.0).toInt().coerceAtLeast(1)
    return if (seconds < 60) {
        "${seconds}s"
    } else {
        String.format(Locale.US, "%dm %02ds", seconds / 60, seconds % 60)
    }
}

@Composable
private fun StageChecklist(
    phase: ScanPhase,
    modifier: Modifier = Modifier
) {
    val discoveryState = when {
        phase == ScanPhase.IDLE || phase == ScanPhase.DISCOVERY -> StageState.SCANNING
        else -> StageState.DONE
    }
    val exposureState = when (phase) {
        ScanPhase.IDLE, ScanPhase.DISCOVERY -> StageState.QUEUED
        ScanPhase.PERMISSION_EXPOSURE -> StageState.SCANNING
        else -> StageState.DONE
    }
    val signatureState = when (phase) {
        ScanPhase.SIGNATURE_MATCH -> StageState.SCANNING
        ScanPhase.COMPLETE -> StageState.DONE
        else -> StageState.QUEUED
    }

    GuardCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            StageRow(title = "Package discovery", state = discoveryState)
            StageDivider()
            StageRow(title = "Permission exposure check", state = exposureState)
            StageDivider()
            StageRow(title = "Local signature matching", state = signatureState)
        }
    }
}

@Composable
private fun StageRow(
    title: String,
    state: StageState
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (state) {
            StageState.DONE -> Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(GuardColors.TealDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Done",
                    tint = GuardColors.Teal,
                    modifier = Modifier.size(13.dp)
                )
            }
            StageState.SCANNING -> CircularProgressIndicator(
                modifier = Modifier.size(19.dp),
                color = GuardColors.Azure,
                trackColor = GuardColors.SurfaceHigh,
                strokeWidth = 2.dp
            )
            StageState.QUEUED -> Box(
                modifier = Modifier
                    .size(19.dp)
                    .border(1.5.dp, GuardColors.Hairline, CircleShape)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = if (state == StageState.QUEUED) GuardColors.TextMuted else GuardColors.TextPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = when (state) {
                StageState.DONE -> "Done"
                StageState.SCANNING -> "Scanning"
                StageState.QUEUED -> "Queued"
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (state == StageState.SCANNING) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = when (state) {
                StageState.DONE -> GuardColors.Teal
                StageState.SCANNING -> GuardColors.AzureSoft
                StageState.QUEUED -> GuardColors.TextMuted
            },
            maxLines = 1
        )
    }
}

@Composable
private fun StageDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(GuardColors.HairlineSoft)
    )
}

@Composable
private fun MiniCounters(progress: ScanProgress) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MiniCounter(
            label = "Needs review",
            count = progress.needsReviewCount,
            icon = Icons.Outlined.WarningAmber,
            accent = GuardColors.Amber,
            tint = GuardColors.AmberDeep.copy(alpha = 0.85f),
            modifier = Modifier.weight(1f)
        )
        MiniCounter(
            label = "Known threats",
            count = progress.knownThreatCount,
            icon = Icons.Outlined.GppBad,
            accent = GuardColors.Coral,
            tint = GuardColors.CoralDeep.copy(alpha = 0.85f),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MiniCounter(
    label: String,
    count: Int,
    icon: ImageVector,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    GuardCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            IconTile(
                icon = icon,
                tint = accent,
                containerColor = tint,
                size = 30.dp,
                iconSize = 16.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = count.toString(),
                    style = MonoMetric.copy(fontSize = 21.sp, lineHeight = 24.sp),
                    color = GuardColors.TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = GuardColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ScanErrorContent(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RadarPanel(
            fraction = 0f,
            active = false,
            complete = false,
            modifier = Modifier.size(220.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Scan interrupted",
            style = MaterialTheme.typography.titleLarge,
            color = GuardColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = GuardColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(12.dp))
        Surface(
            color = GuardColors.SurfaceRaised,
            border = BorderStroke(1.dp, GuardColors.HairlineSoft),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "Your previous results are unchanged.",
                style = MaterialTheme.typography.labelMedium,
                color = GuardColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
            )
        }
    }
}

@Composable
private fun ScanActionButton(
    hasError: Boolean,
    isComplete: Boolean,
    onCancelScan: () -> Unit,
    onRetryScan: () -> Unit,
    onViewResults: () -> Unit
) {
    val buttonShape = RoundedCornerShape(16.dp)
    val buttonModifier = Modifier
        .fillMaxWidth()
        .height(52.dp)

    when {
        hasError -> Button(
            onClick = onRetryScan,
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = GuardColors.Azure,
                contentColor = Color(0xFF041426)
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = buttonModifier
        ) {
            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text("Try Again", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
        }
        isComplete -> Button(
            onClick = onViewResults,
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = GuardColors.Azure,
                contentColor = Color(0xFF041426)
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = buttonModifier
        ) {
            Text("View Results", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(19.dp))
        }
        else -> OutlinedButton(
            onClick = onCancelScan,
            shape = buttonShape,
            border = BorderStroke(1.dp, GuardColors.Hairline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = GuardColors.SurfaceRaised,
                contentColor = GuardColors.TextPrimary
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = buttonModifier
        ) {
            Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text("Cancel Scan", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
        }
    }
}
