package com.permissionguard.app.ui.screens.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.data.repository.ScanSnapshot
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.ui.components.AppIconAvatar
import com.permissionguard.app.ui.components.CountPill
import com.permissionguard.app.ui.components.EmptyStateCard
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.RiskBadge
import com.permissionguard.app.ui.theme.GuardColors
import com.permissionguard.app.ui.theme.MonoCaption
import com.permissionguard.app.ui.theme.SplineSansMono

/**
 * Screen 3 — Installed Apps.
 * Search and browse discovered apps; filter by the four-state risk model.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstalledAppsScreen(
    snapshot: ScanSnapshot,
    onOpenAppDetails: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedRisk by remember { mutableStateOf<RiskClassification?>(null) }

    val filtered = remember(snapshot.apps, query, selectedRisk) {
        snapshot.apps.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.app.appName.contains(query, ignoreCase = true) ||
                item.app.packageName.contains(query, ignoreCase = true)
            val matchesRisk = selectedRisk == null || item.assessment.classification == selectedRisk
            matchesQuery && matchesRisk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Installed Apps",
                style = MaterialTheme.typography.headlineSmall,
                color = GuardColors.TextPrimary
            )
            CountPill(text = "${snapshot.apps.size} apps")
        }

        Spacer(Modifier.height(14.dp))
        SearchField(
            query = query,
            onQueryChange = { query = it }
        )
        Spacer(Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(
                label = "All",
                count = snapshot.apps.size,
                selected = selectedRisk == null,
                onClick = { selectedRisk = null }
            )
            FilterPill(
                label = "No threats",
                count = snapshot.apps.count { it.assessment.classification == RiskClassification.NO_KNOWN_THREATS_DETECTED },
                selected = selectedRisk == RiskClassification.NO_KNOWN_THREATS_DETECTED,
                onClick = {
                    selectedRisk = if (selectedRisk == RiskClassification.NO_KNOWN_THREATS_DETECTED) {
                        null
                    } else {
                        RiskClassification.NO_KNOWN_THREATS_DETECTED
                    }
                }
            )
            FilterPill(
                label = "Needs review",
                count = snapshot.apps.count { it.assessment.classification == RiskClassification.NEEDS_REVIEW },
                selected = selectedRisk == RiskClassification.NEEDS_REVIEW,
                onClick = {
                    selectedRisk = if (selectedRisk == RiskClassification.NEEDS_REVIEW) {
                        null
                    } else {
                        RiskClassification.NEEDS_REVIEW
                    }
                }
            )
            FilterPill(
                label = "Threats",
                count = snapshot.apps.count { it.assessment.classification == RiskClassification.KNOWN_THREAT },
                selected = selectedRisk == RiskClassification.KNOWN_THREAT,
                onClick = {
                    selectedRisk = if (selectedRisk == RiskClassification.KNOWN_THREAT) {
                        null
                    } else {
                        RiskClassification.KNOWN_THREAT
                    }
                }
            )
            FilterPill(
                label = "Unknown",
                count = snapshot.apps.count { it.assessment.classification == RiskClassification.UNKNOWN_INSUFFICIENT_DATA },
                selected = selectedRisk == RiskClassification.UNKNOWN_INSUFFICIENT_DATA,
                onClick = {
                    selectedRisk = if (selectedRisk == RiskClassification.UNKNOWN_INSUFFICIENT_DATA) {
                        null
                    } else {
                        RiskClassification.UNKNOWN_INSUFFICIENT_DATA
                    }
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                EmptyStateCard(
                    icon = {
                        Icon(
                            Icons.Outlined.Apps,
                            contentDescription = null,
                            tint = GuardColors.Teal,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = if (snapshot.apps.isEmpty()) "No scanned apps yet" else "No matching apps",
                    subtitle = if (snapshot.apps.isEmpty()) {
                        "Run a scan from Home to discover the apps on this device."
                    } else {
                        "Try a different search or clear the active filter."
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.app.packageName }) { item ->
                    AppRowCard(
                        appName = item.app.appName,
                        packageName = item.app.packageName,
                        classification = item.assessment.classification,
                        grantedCount = item.app.grantedPermissionsCount,
                        declaredCount = item.app.declaredPermissions.size,
                        onClick = { onOpenAppDetails(item.app.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        color = GuardColors.Surface,
        border = BorderStroke(1.dp, GuardColors.HairlineSoft),
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(start = 13.dp, end = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = GuardColors.TextMuted,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(9.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search app or package name",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = GuardColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = GuardColors.TextPrimary
                    ),
                    cursorBrush = SolidColor(GuardColors.Azure),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Surface(
                    onClick = { onQueryChange("") },
                    color = GuardColors.SurfaceHigh,
                    shape = CircleShape,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = GuardColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Spacer(Modifier.width(6.dp))
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Surface(
        onClick = onClick,
        color = if (selected) GuardColors.AzureDeep.copy(alpha = 0.9f) else GuardColors.SurfaceRaised,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Color(0xFF2A6AAE) else GuardColors.HairlineSoft
        ),
        shape = shape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildAnnotatedString {
                    append(label)
                    withStyle(
                        SpanStyle(
                            fontFamily = SplineSansMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp
                        )
                    ) {
                        append(" ($count)")
                    }
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = if (selected) GuardColors.AzureSoft else GuardColors.TextSecondary,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun AppRowCard(
    appName: String,
    packageName: String,
    classification: RiskClassification,
    grantedCount: Int,
    declaredCount: Int,
    onClick: () -> Unit
) {
    GuardCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconAvatar(
                packageName = packageName,
                appName = appName,
                size = 44.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 20.sp),
                    color = GuardColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = packageName,
                    style = MonoCaption,
                    color = GuardColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RiskBadge(classification, compact = true)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "$grantedCount/$declaredCount granted",
                        style = MonoCaption,
                        color = GuardColors.TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Open details",
                tint = GuardColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
