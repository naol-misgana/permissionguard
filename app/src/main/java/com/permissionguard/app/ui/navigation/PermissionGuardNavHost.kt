package com.permissionguard.app.ui.navigation

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.permissionguard.app.data.repository.ScanRepository
import com.permissionguard.app.data.storage.LocalScanStorage
import com.permissionguard.app.ui.screens.apps.InstalledAppsScreen
import com.permissionguard.app.ui.screens.dashboard.DashboardScreen
import com.permissionguard.app.ui.screens.details.AppDetailsScreen
import com.permissionguard.app.ui.screens.findings.FindingsAlertsScreen
import com.permissionguard.app.ui.screens.scan.DeviceScanScreen
import com.permissionguard.app.ui.screens.security.SecurityCheckScreen
import com.permissionguard.app.ui.screens.settings.SettingsPrivacyScreen
import com.permissionguard.app.ui.theme.GuardColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
) {
    data object Dashboard : AppDestination("dashboard", "Home", Icons.Outlined.Home, Icons.Filled.Home)
    data object InstalledApps : AppDestination("apps", "Apps", Icons.Outlined.Apps, Icons.Filled.Apps)
    data object SecurityCheck : AppDestination("security", "Security", Icons.Outlined.Security, Icons.Filled.Security)
    data object SettingsPrivacy : AppDestination("settings", "Settings", Icons.Outlined.Settings, Icons.Filled.Settings)

    data object DeviceScan : AppDestination("scan", "Device Scan", Icons.Outlined.Shield)
    data object FindingsAlerts : AppDestination("findings", "Findings", Icons.Outlined.NotificationsActive)

    companion object {
        const val APP_DETAILS_ROUTE = "app_details/{packageName}"
        fun appDetails(packageName: String) = "app_details/${Uri.encode(packageName)}"
    }
}

private val mainDestinations = listOf(
    AppDestination.Dashboard,
    AppDestination.InstalledApps,
    AppDestination.SecurityCheck,
    AppDestination.SettingsPrivacy
)

/** Routes that belong to the four-tab shell. Task flows and detail pages hide it. */
private val bottomBarRoutes = mainDestinations.map { it.route }.toSet()

@Composable
fun PermissionGuardNavHost(
    scanRepository: ScanRepository,
    localStorage: LocalScanStorage
) {
    val navController = rememberNavController()
    val snapshot by scanRepository.snapshot.collectAsState()
    val settings by localStorage.settings.collectAsState()
    val history by localStorage.history.collectAsState()
    val scope = rememberCoroutineScope()
    var scanJob by remember { mutableStateOf<Job?>(null) }

    val launchScan: () -> Unit = {
        scanJob?.cancel()
        scanJob = scope.launch { scanRepository.runScan() }
    }
    val cancelScan: () -> Unit = {
        scanRepository.cancelScan()
        scanJob?.cancel()
        scanJob = null
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = GuardColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                GuardBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { dest ->
                        navController.navigate(dest.route) {
                            popUpTo(AppDestination.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(AppDestination.Dashboard.route) {
                DashboardScreen(
                    snapshot = snapshot,
                    onStartScan = {
                        navController.navigate(AppDestination.DeviceScan.route) { launchSingleTop = true }
                        launchScan()
                    },
                    onOpenApps = { navController.navigate(AppDestination.InstalledApps.route) },
                    onOpenFindings = { navController.navigate(AppDestination.FindingsAlerts.route) },
                    onOpenAppDetails = { pkg -> navController.navigate(AppDestination.appDetails(pkg)) }
                )
            }
            composable(AppDestination.InstalledApps.route) {
                InstalledAppsScreen(
                    snapshot = snapshot,
                    onOpenAppDetails = { pkg -> navController.navigate(AppDestination.appDetails(pkg)) }
                )
            }
            composable(AppDestination.SecurityCheck.route) {
                SecurityCheckScreen(
                    snapshot = snapshot,
                    settings = settings,
                    onOpenScan = {
                        navController.navigate(AppDestination.DeviceScan.route) { launchSingleTop = true }
                        launchScan()
                    },
                    onOpenSettings = { navController.navigate(AppDestination.SettingsPrivacy.route) }
                )
            }
            composable(AppDestination.SettingsPrivacy.route) {
                SettingsPrivacyScreen(
                    settings = settings,
                    history = history,
                    onUpdateSettings = { localStorage.updateSettings(it) },
                    onClearHistory = { localStorage.clearHistory() }
                )
            }
            composable(AppDestination.DeviceScan.route) {
                DeviceScanScreen(
                    snapshot = snapshot,
                    onBack = {
                        if (snapshot.isScanning) cancelScan()
                        navController.popBackStack()
                    },
                    onCancelScan = cancelScan,
                    onRetryScan = launchScan,
                    onViewResults = {
                        scanRepository.resetToIdle()
                        navController.popBackStack()
                    }
                )
            }
            composable(AppDestination.FindingsAlerts.route) {
                FindingsAlertsScreen(
                    snapshot = snapshot,
                    onOpenAppDetails = { pkg -> navController.navigate(AppDestination.appDetails(pkg)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = AppDestination.APP_DETAILS_ROUTE,
                arguments = listOf(navArgument("packageName") { type = NavType.StringType })
            ) { backStackEntry ->
                val pkg = backStackEntry.arguments?.getString("packageName").orEmpty()
                AppDetailsScreen(
                    assessedApp = scanRepository.findApp(pkg),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun GuardBottomBar(
    currentRoute: String?,
    onSelect: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A1322))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(GuardColors.HairlineSoft)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(70.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            mainDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                val iconColor by animateColorAsState(
                    targetValue = if (selected) GuardColors.Azure else GuardColors.TextMuted,
                    animationSpec = tween(180),
                    label = "tabIcon"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (selected) GuardColors.AzureSoft else GuardColors.TextMuted,
                    animationSpec = tween(180),
                    label = "tabLabel"
                )
                val pillColor by animateColorAsState(
                    targetValue = if (selected) GuardColors.AzureDeep.copy(alpha = 0.85f) else Color.Transparent,
                    animationSpec = tween(180),
                    label = "tabPill"
                )
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onSelect(dest) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(pillColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.icon,
                            contentDescription = dest.label,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
