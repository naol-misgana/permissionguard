package com.permissionguard.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.permissionguard.app.ui.navigation.PermissionGuardNavHost
import com.permissionguard.app.ui.theme.PermissionGuardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val app = application as PermissionGuardApp
        setContent {
            PermissionGuardTheme {
                PermissionGuardNavHost(
                    scanRepository = app.scanRepository,
                    localStorage = app.localStorage
                )
            }
        }
    }
}
