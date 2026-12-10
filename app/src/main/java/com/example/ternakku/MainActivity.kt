// [ACTIVITY-ENTRY] Single-activity host for Jetpack Compose; enables edge-to-edge UI and launches TernakKuNavHost.
// KEYWORDS: mainactivity, activity, compose, setcontent, edge-to-edge, navhost
package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.navigation.TernakKuNavHost
import com.example.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Grab shared dependencies from TernakKuApplication instead of recreating them per screen.
        val appContainer = (application as TernakKuApplication).container
        setContent {
            TernakKUTheme {
                TernakKuNavHost(container = appContainer)
            }
        }
    }
}
