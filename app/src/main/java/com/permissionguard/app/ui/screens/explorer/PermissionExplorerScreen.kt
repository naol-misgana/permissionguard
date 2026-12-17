package com.permissionguard.app.ui.screens.explorer

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.permissionguard.app.data.repository.ScanSnapshot
import com.permissionguard.app.domain.model.PermissionCategory
import com.permissionguard.app.ui.components.AppIconAvatar
import com.permissionguard.app.ui.components.EmptyStateCard
import com.permissionguard.app.ui.components.GuardCard
import com.permissionguard.app.ui.components.RiskBadge

/**
 * Permission Explorer module (SRS §3, FR-04):
 * Browse apps by camera, microphone, location, contacts, SMS, files, and special access.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PermissionExplorerScreen(
    snapshot: ScanSnapshot,
    onOpenAppDetails: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(PermissionCategory.CAMERA) }

    val matchingApps = remember(snapshot.apps, selectedCategory) {
        snapshot.apps.filter { assessed ->
            assessed.app.declaredPermissions.any { it.descriptor?.category == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Permission Explorer", style = MaterialTheme.typography.headlineSmall)
        Text(
            "See which discovered apps request or hold sensitive device capabilities.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PermissionCategory.entries.filter { it != PermissionCategory.OTHER }.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(cat),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(cat.displayName) }
                )
            }
        }

        Text(
            "${matchingApps.size} apps declare ${selectedCategory.displayName.lowercase()} permissions",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (matchingApps.isEmpty()) {
            EmptyStateCard(
                icon = {
                    Icon(
                        categoryIcon(selectedCategory),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                title = "No apps found",
                subtitle = "No discovered apps declare ${selectedCategory.displayName.lowercase()} permissions."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matchingApps, key = { it.app.packageName }) { item ->
                    val permsInCategory = item.app.declaredPermissions.filter {
                        it.descriptor?.category == selectedCategory
                    }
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
                                size = 42.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    item.app.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                RiskBadge(item.assessment.classification, compact = true)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    permsInCategory.forEach { perm ->
                                        val (state, bg, fg) = when (perm.isGranted) {
                                            true -> Triple("Granted", Color(0xFFECFDF5), Color(0xFF065F46))
                                            false -> Triple("Not granted", Color(0xFFF1F5F9), Color(0xFF475569))
                                            null -> Triple("Declared", Color(0xFFEFF6FF), Color(0xFF1E40AF))
                                        }
                                        Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                "${perm.descriptor?.shortTitle ?: perm.androidName.substringAfterLast('.')} • $state",
                                                color = fg,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Open details",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun categoryIcon(category: PermissionCategory): ImageVector = when (category) {
    PermissionCategory.CAMERA -> Icons.Outlined.CameraAlt
    PermissionCategory.MICROPHONE -> Icons.Outlined.Mic
    PermissionCategory.LOCATION -> Icons.Outlined.LocationOn
    PermissionCategory.CONTACTS -> Icons.Outlined.Contacts
    PermissionCategory.CALL_LOGS -> Icons.Outlined.Call
    PermissionCategory.SMS -> Icons.Outlined.Sms
    PermissionCategory.CALENDAR -> Icons.Outlined.CalendarMonth
    PermissionCategory.PHOTOS_MEDIA -> Icons.Outlined.PhotoLibrary
    PermissionCategory.FILES -> Icons.Outlined.Folder
    PermissionCategory.NEARBY_DEVICES -> Icons.Outlined.Bluetooth
    PermissionCategory.SPECIAL_ACCESS -> Icons.Outlined.AdminPanelSettings
    PermissionCategory.OTHER -> Icons.Outlined.Shield
}
