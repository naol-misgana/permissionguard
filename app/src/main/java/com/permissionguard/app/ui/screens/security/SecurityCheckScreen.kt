package com.permissionguard.app.ui.screens.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.repository.ScanSnapshot
import com.permissionguard.app.data.storage.UserPrivacySettings
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.ui.components.CountPill
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.GuardDivider
import com.permissionguard.app.ui.components.IconTile
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoMetric

/**
 * Screen — Security Check.
 * Threat-intelligence lookup status and Google Play Protect guidance.
 */
@Composable
fun SecurityCheckScreen(
    snapshot: ScanSnapshot,
    settings: UserPrivacySettings,
    onOpenScan: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val unknownCount = snapshot.apps.count { it.assessment.classification == RiskClassification.UNKNOWN_INSUFFICIENT_DATA }
    val threatCount = snapshot.apps.count { it.assessment.classification == RiskClassification.KNOWN_THREAT }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Security Check",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GuardColors.TextPrimary
                )
                CountPill(
                    text = if (settings.threatLookupEnabled) "Lookups on" else "Local only",
                    containerColor = if (settings.threatLookupEnabled) GuardColors.TealDeep.copy(alpha = 0.7f) else GuardColors.SurfaceRaised,
                    borderColor = if (settings.threatLookupEnabled) Color(0xFF1A5753) else GuardColors.Hairline,
                    contentColor = if (settings.threatLookupEnabled) GuardColors.Teal else GuardColors.TextSecondary
                )
            }
        }

        item {
            GuardCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconTile(
                            icon = if (settings.threatLookupEnabled) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                            tint = if (settings.threatLookupEnabled) GuardColors.AzureSoft else GuardColors.TextMuted,
                            containerColor = if (settings.threatLookupEnabled) GuardColors.AzureDeep.copy(alpha = 0.75f) else GuardColors.SurfaceHigh,
                            borderColor = if (settings.threatLookupEnabled) Color(0xFF1F4F82) else GuardColors.Hairline,
                            size = 42.dp,
                            iconSize = 22.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Threat-Intelligence Status",
                                style = MaterialTheme.typography.titleMedium,
                                color = GuardColors.TextPrimary
                            )
                            Text(
                                if (settings.threatLookupEnabled) "Lookups enabled" else "Local-only mode",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (settings.threatLookupEnabled) GuardColors.AzureSoft else GuardColors.TextSecondary
                            )
                        }
                    }

                    Text(
                        if (settings.threatLookupEnabled) {
                            "External hash/package lookups are enabled. Apps with unavailable lookup results are marked 'Unknown / insufficient data' ($unknownCount apps)."
                        } else {
                            "External threat-intelligence lookups are disabled. Only local permission and purpose rules are running."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GuardColors.TextSecondary
                    )

                    GuardDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBlock(
                            label = "Known threat matches",
                            value = threatCount,
                            accent = if (threatCount > 0) GuardColors.Coral else GuardColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBlock(
                            label = "Unknown data",
                            value = unknownCount,
                            accent = GuardColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenScan,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GuardColors.Azure,
                                contentColor = Color(0xFF041426)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Run Check", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GuardColors.Hairline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GuardColors.TextPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Settings", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp), maxLines = 1)
                        }
                    }
                }
            }
        }

        item {
            GuardCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconTile(
                            icon = Icons.Outlined.VerifiedUser,
                            tint = GuardColors.Green,
                            containerColor = GuardColors.GreenDeep,
                            borderColor = GuardColors.GreenBorder,
                            size = 42.dp,
                            iconSize = 22.dp
                        )
                        Text(
                            "Google Play Protect Guidance",
                            style = MaterialTheme.typography.titleMedium,
                            color = GuardColors.TextPrimary
                        )
                    }
                    Text(
                        "PermissionGuard complements—and does not replace—Google Play Protect. To run Google's on-device malware scan, open the Google Play Store app, tap your profile icon, and select Play Protect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GuardColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricBlock(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = GuardColors.TextMuted,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value.toString(),
            style = MonoMetric.copy(fontSize = 24.sp, lineHeight = 28.sp),
            color = accent,
            maxLines = 1
        )
    }
}
