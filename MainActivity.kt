package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.HedKpTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.PortalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HedKpTheme {
                val portalViewModel: PortalViewModel = viewModel()
                val uiState by portalViewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner, portalViewModel) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            portalViewModel.onActivityResumed()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                AnimatedContent(
                    targetState = uiState.currentDestination,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(260)) togetherWith
                            fadeOut(animationSpec = tween(220))
                    },
                    label = "screen_transition"
                ) { destination ->
                    when (destination) {
                        AppDestination.SPLASH -> {
                            SplashScreen(
                                onSplashFinished = portalViewModel::completeSplash
                            )
                        }

                        AppDestination.WELCOME -> {
                            WelcomeScreen(
                                onEnterDashboard = portalViewModel::enterDashboard
                            )
                        }

                        AppDestination.DASHBOARD -> {
                            DashboardScreen(
                                uiState = uiState,
                                onPortalLaunched = portalViewModel::onPortalLaunched,
                                onDismissReturnBanner = portalViewModel::dismissReturnBanner,
                                onBackToWelcome = portalViewModel::returnToWelcome
                            )
                        }
                    }
                }
            }
        }
    }
}
