package com.permissionguard.app.ui.screens.settings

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.storage.ScanHistoryEntry
import com.permissionguard.app.data.storage.UserPrivacySettings
import com.permissionguard.app.ui.components.CountPill
import com.permissionguard.app.ui.components.EmptyStateCard
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.GuardDivider
import com.permissionguard.app.ui.components.IconTile
import com.permissionguard.app.ui.components.formatTimestamp
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoCaption

/**
 * Screen — Settings & Privacy.
 * Control scanning, minimized data sharing, notifications, and local history.
 */
@Composable
fun SettingsPrivacyScreen(
    settings: UserPrivacySettings,
    history: List<ScanHistoryEntry>,
    onUpdateSettings: ((UserPrivacySettings) -> UserPrivacySettings) -> Unit,
    onClearHistory: () -> Unit
) {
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
                    text = "Settings & Privacy",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GuardColors.TextPrimary
                )
                CountPill(text = "Local-first")
            }
        }

        item {
            GuardCard {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    SettingToggle(
                        icon = Icons.Outlined.CloudSync,
                        title = "External threat-intelligence lookups",
                        subtitle = "Disabled by default. Sends only minimized package IDs or APK SHA-256 hashes—never APK files or personal data.",
                        checked = settings.threatLookupEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(threatLookupEnabled = enabled) }
                        }
                    )
                    GuardDivider()
                    SettingToggle(
                        icon = Icons.Outlined.PhoneAndroid,
                        title = "Include system apps in scan",
                        subtitle = "Show pre-installed system packages alongside user-installed apps.",
                        checked = settings.includeSystemApps,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(includeSystemApps = enabled) }
                        }
                    )
                    GuardDivider()
                    SettingToggle(
                        icon = Icons.Outlined.Save,
                        title = "Save local scan history",
                        subtitle = "Keep a local summary of past scans on this device.",
                        checked = settings.saveScanHistory,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(saveScanHistory = enabled) }
                        }
                    )
                    GuardDivider()
                    SettingToggle(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "Alerts for significant findings",
                        subtitle = "Notify when a new high-confidence threat or permission change is detected.",
                        checked = settings.alertsEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(alertsEnabled = enabled) }
                        }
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
                Text(
                    "Local Scan History (${history.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = GuardColors.TextPrimary
                )
                OutlinedButton(
                    onClick = onClearHistory,
                    enabled = history.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GuardColors.Hairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = GuardColors.Coral,
                        disabledContentColor = GuardColors.TextMuted
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Clear", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp))
                }
            }
        }

        if (history.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = {
                        Icon(
                            Icons.Outlined.History,
                            contentDescription = null,
                            tint = GuardColors.Teal,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = "No saved scan history",
                    subtitle = "Scan summaries will appear here when local history saving is enabled."
                )
            }
        } else {
            items(history) { entry ->
                GuardCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            formatTimestamp(entry.timestampMs),
                            style = MaterialTheme.typography.titleSmall,
                            color = GuardColors.TextPrimary
                        )
                        Text(
                            "Apps: ${entry.totalApps} · Needs review: ${entry.needsReviewCount} · Threats: ${entry.knownThreatCount} · Unknown: ${entry.unknownCount}",
                            style = MonoCaption,
                            color = GuardColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(
            icon = icon,
            tint = GuardColors.AzureSoft,
            containerColor = GuardColors.AzureDeep.copy(alpha = 0.6f),
            size = 36.dp,
            iconSize = 18.dp
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = GuardColors.TextPrimary
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GuardColors.TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF041426),
                checkedTrackColor = GuardColors.Azure,
                uncheckedThumbColor = GuardColors.TextSecondary,
                uncheckedTrackColor = GuardColors.SurfaceHigh,
                uncheckedBorderColor = GuardColors.Hairline
            )
        )
    }
}
