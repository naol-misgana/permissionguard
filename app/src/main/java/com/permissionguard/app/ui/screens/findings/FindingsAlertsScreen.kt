package com.permissionguard.app.ui.screens.findings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.repository.ScanSnapshot
import com.permissionguard.app.ui.components.AppIconAvatar
import com.permissionguard.app.ui.components.CountPill
import com.permissionguard.app.ui.components.EmptyStateCard
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.GuardDivider
import com.permissionguard.app.ui.components.RiskBadge
import com.permissionguard.app.ui.components.formatTimestamp
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoCaption

/**
 * Screen — Findings & Alerts.
 * Detected concerns with date, reason, evidence source, and recommended action.
 */
@Composable
fun FindingsAlertsScreen(
    snapshot: ScanSnapshot,
    onOpenAppDetails: (String) -> Unit,
    onBack: () -> Unit
) {
    val appsWithFindings = snapshot.apps.filter { it.assessment.findings.isNotEmpty() }
    val totalFindings = appsWithFindings.sumOf { it.assessment.findings.size }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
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
                    text = "Findings & Alerts",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp),
                    color = GuardColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                CountPill(
                    text = "$totalFindings found",
                    containerColor = if (totalFindings == 0) GuardColors.SurfaceRaised else GuardColors.AmberDeep.copy(alpha = 0.8f),
                    borderColor = if (totalFindings == 0) GuardColors.Hairline else GuardColors.AmberBorder,
                    contentColor = if (totalFindings == 0) GuardColors.TextSecondary else GuardColors.Amber
                )
            }
        }

        if (appsWithFindings.isEmpty()) {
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
                    title = "No findings to review",
                    subtitle = "No findings from the latest check. Remember: this is not a guarantee of safety."
                )
            }
        } else {
            items(appsWithFindings, key = { it.app.packageName }) { item ->
                GuardCard(onClick = { onOpenAppDetails(item.app.packageName) }) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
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
                                    item.app.appName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 20.sp),
                                    color = GuardColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    item.app.packageName,
                                    style = MonoCaption,
                                    color = GuardColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                RiskBadge(item.assessment.classification, compact = true)
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Open details",
                                tint = GuardColors.TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        item.assessment.findings.forEachIndexed { idx, finding ->
                            if (idx > 0) {
                                GuardDivider()
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                    "Source: ${finding.evidenceSource} • Checked: ${formatTimestamp(finding.checkedAtMs)}",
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
            }
        }
    }
}
