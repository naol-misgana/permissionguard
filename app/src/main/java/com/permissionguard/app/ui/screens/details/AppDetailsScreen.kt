package com.permissionguard.app.ui.screens.details

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.device.AndroidSettingsNavigator
import com.permissionguard.app.data.repository.AssessedApp
import com.permissionguard.app.ui.components.AppIconAvatar
import com.permissionguard.app.ui.components.CountPill
import com.permissionguard.app.ui.components.EmptyStateCard
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.GuardDivider
import com.permissionguard.app.ui.components.PermissionStateChip
import com.permissionguard.app.ui.components.RiskBadge
import com.permissionguard.app.ui.components.formatTimestamp
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoCaption

/**
 * Screen — App Details.
 * App identity, source, version, declared vs granted permissions,
 * transparent assessment with evidence, and Android Settings navigation.
 */
@Composable
fun AppDetailsScreen(
    assessedApp: AssessedApp?,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp)
    ) {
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
                text = "App Details",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp),
                color = GuardColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.size(12.dp))

        if (assessedApp == null) {
            EmptyStateCard(
                icon = {
                    Icon(
                        Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = GuardColors.Teal,
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = "App details unavailable",
                subtitle = "Try refreshing the scan from Home."
            )
            return@Column
        }

        val app = assessedApp.app
        val assessment = assessedApp.assessment

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GuardCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconAvatar(
                                packageName = app.packageName,
                                appName = app.appName,
                                size = 52.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    app.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GuardColors.TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    app.packageName,
                                    style = MonoCaption,
                                    color = GuardColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        RiskBadge(assessment.classification)

                        GuardDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetaBlock("Version", "${app.versionName} (${app.versionCode})", Modifier.weight(1f))
                            MetaBlock("Installer", app.installerDisplayName, Modifier.weight(1f))
                        }
                        MetaBlock("Last updated", formatTimestamp(app.lastUpdateTimeMs))

                        Text(
                            assessment.classification.summaryDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = GuardColors.TextSecondary
                        )

                        Surface(
                            color = GuardColors.SurfaceRaised,
                            border = BorderStroke(1.dp, GuardColors.HairlineSoft),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = GuardColors.Azure,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    assessment.importantNote,
                                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                                    color = GuardColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { AndroidSettingsNavigator.openAppDetailsSettings(context, app.packageName) },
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
                        Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("App Settings", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { AndroidSettingsNavigator.openPlayStoreAppListing(context, app.packageName) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GuardColors.Hairline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GuardColors.TextPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Store Listing", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), maxLines = 1)
                    }
                }
            }

            if (assessment.findings.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Assessment Findings",
                            style = MaterialTheme.typography.titleMedium,
                            color = GuardColors.TextPrimary
                        )
                        CountPill(
                            text = "${assessment.findings.size}",
                            containerColor = GuardColors.AmberDeep.copy(alpha = 0.8f),
                            borderColor = GuardColors.AmberBorder,
                            contentColor = GuardColors.Amber
                        )
                    }
                }
                items(assessment.findings) { finding ->
                    GuardCard {
                        Column(
                            modifier = Modifier.padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                finding.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = GuardColors.TextPrimary
                            )
                            Text(
                                finding.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = GuardColors.TextSecondary
                            )
                            Text(
                                "Confidence: ${finding.confidence.label} · Source: ${finding.evidenceSource}",
                                style = MonoCaption,
                                color = GuardColors.TextMuted
                            )
                            Text(
                                "Next step: ${finding.recommendedAction}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GuardColors.AzureSoft
                            )
                        }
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
                        "Permissions",
                        style = MaterialTheme.typography.titleMedium,
                        color = GuardColors.TextPrimary
                    )
                    CountPill(text = "${app.declaredPermissions.size}")
                }
            }

            if (app.declaredPermissions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = GuardColors.Teal,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        title = "No declared permissions",
                        subtitle = "This app does not declare any Android permissions in its manifest."
                    )
                }
            } else {
                items(app.declaredPermissions) { perm ->
                    GuardCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    perm.descriptor?.shortTitle ?: perm.androidName.substringAfterLast('.'),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GuardColors.TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                PermissionStateChip(
                                    label = when (perm.isGranted) {
                                        true -> "Granted"
                                        false -> "Not granted"
                                        null -> "Declared"
                                    },
                                    state = perm.isGranted
                                )
                            }
                            Text(
                                perm.androidName,
                                style = MonoCaption,
                                color = GuardColors.TextMuted
                            )
                            perm.descriptor?.let { desc ->
                                Text(
                                    desc.plainExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GuardColors.TextSecondary
                                )
                                Text(
                                    "Typical use: ${desc.typicalUseCases}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuardColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = GuardColors.TextMuted
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = GuardColors.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
