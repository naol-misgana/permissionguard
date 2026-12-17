package com.permissionguard.app.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.repository.ScanSnapshot
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.ui.components.AppIconAvatar
import com.permissionguard.app.ui.components.EmptyStateCard
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.IconTile
import com.permissionguard.app.ui.components.LocalBadge
import com.permissionguard.app.ui.components.RiskBadge
import com.permissionguard.app.ui.components.formatFriendlyTimestamp
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoMetric

/**
 * Screen 1 — Device Overview (Home).
 * Summarizes scan status, discovered app counts, and notable findings.
 */
@Composable
fun DashboardScreen(
    snapshot: ScanSnapshot,
    onStartScan: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenFindings: () -> Unit,
    onOpenAppDetails: (String) -> Unit
) {
    val needsReview = snapshot.apps.filter { it.assessment.classification == RiskClassification.NEEDS_REVIEW }
    val knownThreats = snapshot.apps.filter { it.assessment.classification == RiskClassification.KNOWN_THREAT }
    val unknown = snapshot.apps.filter { it.assessment.classification == RiskClassification.UNKNOWN_INSUFFICIENT_DATA }
    val notable = (knownThreats + needsReview).take(5)
    val findingsCount = needsReview.size + knownThreats.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HomeHeader() }

        item {
            DeviceOverviewHero(
                snapshot = snapshot,
                onStartScan = onStartScan
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Discovered",
                        count = snapshot.apps.size,
                        icon = Icons.Outlined.Apps,
                        accent = GuardColors.AzureSoft,
                        tint = GuardColors.AzureDeep.copy(alpha = 0.7f),
                        onClick = onOpenApps,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Needs review",
                        count = needsReview.size,
                        icon = Icons.Outlined.WarningAmber,
                        accent = GuardColors.Amber,
                        tint = GuardColors.AmberDeep.copy(alpha = 0.8f),
                        onClick = onOpenFindings,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Known threats",
                        count = knownThreats.size,
                        icon = Icons.Outlined.GppBad,
                        accent = GuardColors.Coral,
                        tint = GuardColors.CoralDeep.copy(alpha = 0.8f),
                        onClick = onOpenFindings,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Unknown data",
                        count = unknown.size,
                        icon = Icons.Outlined.HelpOutline,
                        accent = GuardColors.TextSecondary,
                        tint = GuardColors.SurfaceHigh,
                        onClick = onOpenApps,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { VisibilityNotice() }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenApps,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GuardColors.Hairline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GuardColors.TextPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(
                        "Browse All Apps",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                        maxLines = 1
                    )
                }
                Button(
                    onClick = onOpenFindings,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuardColors.Azure,
                        contentColor = Color(0xFF041426)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(
                        "Findings ($findingsCount)",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                        maxLines = 1
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notable Findings", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (notable.isEmpty()) "All clear" else "${notable.size} flagged",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (notable.isEmpty()) GuardColors.Teal else GuardColors.Amber
                )
            }
        }

        if (notable.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = {
                        Icon(
                            Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = GuardColors.Teal,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = "No urgent findings",
                    subtitle = "No apps need review or match a known threat in the latest scan."
                )
            }
        } else {
            items(notable, key = { it.app.packageName }) { item ->
                GuardCard(onClick = { onOpenAppDetails(item.app.packageName) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconAvatar(
                            packageName = item.app.packageName,
                            appName = item.app.appName,
                            size = 44.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.app.appName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.app.packageName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = GuardColors.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            RiskBadge(item.assessment.classification, compact = true)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Open details",
                            tint = GuardColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconTile(
            icon = Icons.Outlined.Shield,
            tint = GuardColors.AzureSoft,
            containerColor = GuardColors.AzureDeep.copy(alpha = 0.75f),
            borderColor = Color(0xFF1F4F82),
            size = 42.dp,
            iconSize = 23.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PermissionGuard",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 25.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Privacy-awareness & app security",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = GuardColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        LocalBadge()
    }
}

@Composable
private fun DeviceOverviewHero(
    snapshot: ScanSnapshot,
    onStartScan: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF11414B),
            Color(0xFF152D45),
            Color(0xFF111B2F)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0x6646D8C6),
            Color(0x332C4867),
            Color(0x262C4867)
        )
    )
    val checkedLabel = when {
        snapshot.lastScanMs != null -> "Last checked · ${formatFriendlyTimestamp(snapshot.lastScanMs)}"
        snapshot.isScanning -> "Scanning installed packages"
        else -> "Not checked yet · Run your first scan"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(gradient)
            .border(1.dp, borderBrush, shape)
            .padding(horizontal = 18.dp, vertical = 17.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Device Overview",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp),
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = checkedLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB9CEDD),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onStartScan,
                    enabled = !snapshot.isScanning,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0A1B2E),
                        disabledContainerColor = Color.White.copy(alpha = 0.6f),
                        disabledContentColor = Color(0xFF0A1B2E)
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Scan",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(GuardColors.Teal)
                )
                Text(
                    text = if (snapshot.isScanning) {
                        "Scan in progress"
                    } else {
                        "On-device checks only · No account needed"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB9D9DB)
                )
            }

            snapshot.errorMessage?.let { message ->
                Surface(
                    color = Color(0x33FF7D72),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        color = Color(0xFFFFD5D1),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VisibilityNotice() {
    Surface(
        color = GuardColors.SurfaceRaised,
        border = BorderStroke(1.dp, GuardColors.HairlineSoft),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = GuardColors.Azure,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = buildAnnotatedString {
                    append("Android 11+ limits package visibility. ")
                    withStyle(SpanStyle(color = GuardColors.TextPrimary, fontWeight = FontWeight.SemiBold)) {
                        append("No known threats does not mean verified safe.")
                    }
                },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = GuardColors.TextSecondary
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    count: Int,
    icon: ImageVector,
    accent: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GuardCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconTile(
                    icon = icon,
                    tint = accent,
                    containerColor = tint,
                    size = 33.dp,
                    iconSize = 18.dp
                )
                Text(
                    text = count.toString(),
                    style = MonoMetric.copy(fontSize = 25.sp, lineHeight = 29.sp),
                    color = GuardColors.TextPrimary,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                color = GuardColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
