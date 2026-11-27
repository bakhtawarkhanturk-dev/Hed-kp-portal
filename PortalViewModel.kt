package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.PortalCatalog
import com.example.model.PortalItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppDestination {
    SPLASH,
    WELCOME,
    DASHBOARD
}

data class PortalUiState(
    val currentDestination: AppDestination = AppDestination.SPLASH,
    val portals: List<PortalItem> = PortalCatalog.officialPortals,
    val lastOpenedPortalTitle: String? = null,
    val isReturningFromBrowser: Boolean = false
)

class PortalViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PortalUiState())
    val uiState: StateFlow<PortalUiState> = _uiState.asStateFlow()

    fun completeSplash() {
        _uiState.update { state ->
            if (state.currentDestination == AppDestination.SPLASH) {
                state.copy(currentDestination = AppDestination.WELCOME)
            } else {
                state
            }
        }
    }

    fun enterDashboard() {
        _uiState.update { it.copy(currentDestination = AppDestination.DASHBOARD) }
    }

    fun returnToWelcome() {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.WELCOME,
                isReturningFromBrowser = false
            )
        }
    }

    fun onPortalLaunched(portalTitle: String) {
        _uiState.update {
            it.copy(
                lastOpenedPortalTitle = portalTitle,
                isReturningFromBrowser = false
            )
        }
    }

    fun onActivityResumed() {
        _uiState.update { state ->
            if (state.currentDestination == AppDestination.DASHBOARD && state.lastOpenedPortalTitle != null) {
                state.copy(isReturningFromBrowser = true)
            } else {
                state
            }
        }
    }

    fun dismissReturnBanner() {
        _uiState.update { it.copy(isReturningFromBrowser = false) }
    }
}
