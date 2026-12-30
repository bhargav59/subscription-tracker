package com.subtracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.subtracker.app.ui.navigation.NavGraph
import com.subtracker.app.ui.theme.SubTrackerTheme
import com.subtracker.app.viewmodel.SubscriptionViewModel

/**
 * Main entry point for the SubTracker Android app.
 * Sets up edge-to-edge display and Compose UI with the SubTracker theme.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: SubscriptionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SubTrackerTheme {
                NavGraph(viewModel = viewModel)
            }
        }
    }
}
