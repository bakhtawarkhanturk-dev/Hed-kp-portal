package com.example

import com.example.model.PortalCatalog
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.PortalViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun portalCatalog_hasExactFourPortalsInRequiredOrder() {
        val portals = PortalCatalog.officialPortals
        assertEquals(4, portals.size)
        assertEquals(listOf("careers", "ams", "admission", "mis"), portals.map { it.id })
        assertEquals(
            listOf(
                "careers.hed.gkp.pk",
                "ams.hed.gkp.pk",
                "admission.hed.gkp.pk",
                "175.107.63.213"
            ),
            portals.map { it.hostLabel }
        )
    }

    @Test
    fun portalViewModel_transitionsAndReturnBannerWork() {
        val viewModel = PortalViewModel()
        assertEquals(AppDestination.SPLASH, viewModel.uiState.value.currentDestination)

        viewModel.completeSplash()
        assertEquals(AppDestination.WELCOME, viewModel.uiState.value.currentDestination)

        viewModel.enterDashboard()
        assertEquals(AppDestination.DASHBOARD, viewModel.uiState.value.currentDestination)

        viewModel.onPortalLaunched("Careers Portal")
        assertFalse(viewModel.uiState.value.isReturningFromBrowser)

        viewModel.onActivityResumed()
        assertTrue(viewModel.uiState.value.isReturningFromBrowser)
        assertEquals("Careers Portal", viewModel.uiState.value.lastOpenedPortalTitle)

        viewModel.dismissReturnBanner()
        assertFalse(viewModel.uiState.value.isReturningFromBrowser)

        viewModel.returnToWelcome()
        assertEquals(AppDestination.WELCOME, viewModel.uiState.value.currentDestination)
    }
}
