package com.northfield.mintloupe.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.mintloupe.AppContainer
import com.northfield.mintloupe.MintLoupeApp
import com.northfield.mintloupe.MintLoupeRootShell
import com.northfield.mintloupe.data.local.MintLoupeDatabase
import com.northfield.mintloupe.ui.theme.MintLoupeTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MintLoupeComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun launchShell(): MintLoupeViewModel {
        val app = ApplicationProvider.getApplicationContext<MintLoupeApp>()
        val db = Room.inMemoryDatabaseBuilder(app, MintLoupeDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val vm = MintLoupeViewModel(
            app,
            AppContainer(
                app,
                databaseOverride = db,
                aiDispatcherOverride = Dispatchers.Main.immediate,
            ),
        )
        composeRule.setContent {
            val state = vm.uiState.collectAsStateWithLifecycle().value
            val msg = vm.snackbar.collectAsStateWithLifecycle().value
            MintLoupeTheme {
                MintLoupeRootShell(state = state, snackbarMessage = msg, viewModel = vm)
            }
        }
        return vm
    }

    @Test
    fun loupeFilterAndBullionMeltCalculator_workOffline() {
        val vm = launchShell()

        composeRule.onNodeWithTag("loupe_reticle_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("zoom_8x").performScrollTo().performClick()
        composeRule.onNodeWithTag("filter_negative_invert").performScrollTo().performClick()
        assertEquals(8f, vm.uiState.value.workbench.zoomLevel, 0.01f)

        composeRule.onNodeWithTag("nav_bullion").performClick()
        composeRule.onNodeWithTag("preset_gold_eagle_1oz").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_melt_usd").assertTextContains("$2650", substring = true)
    }

    @Test
    fun sheldonLadderSave_andProAiInspection_endToEnd() {
        val vm = launchShell()

        // Navigate to Grade Studio, step grade up, and save to Room Album
        composeRule.onNodeWithTag("nav_grade").performClick()
        composeRule.onNodeWithTag("btn_grade_plus").performClick()
        composeRule.onNodeWithTag("txt_selected_grade").assertTextContains("MS-64", substring = true)
        composeRule.onNodeWithTag("input_specimen_title").performScrollTo().performTextReplacement("1889-CC Morgan")
        composeRule.onNodeWithTag("btn_save_specimen").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.specimens.isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("txt_album_count").assertTextContains("1", substring = true)

        // Enable Debug Pro Preview and run AI Mint-Mark Inspection
        composeRule.onNodeWithTag("btn_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_debug_pro")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.isProActive
        }
        composeRule.onNodeWithTag("btn_close_settings")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_loupe").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_ai_inspect")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        val afterClick = vm.uiState.value
        assertNotNull(
            "Expected latestAiResult != null, got isPro=${afterClick.isProActive}, " +
                "inspecting=${afterClick.workbench.isAiInspecting}, " +
                "sheet=${afterClick.workbench.showSettingsSheet}, " +
                "route=${afterClick.workbench.activeRoute}, snack=${vm.snackbar.value}",
            afterClick.workbench.latestAiResult,
        )
        composeRule.onNodeWithTag("ai_result_source_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_close_ai_dialog")
            .performSemanticsAction(SemanticsActions.OnClick)
    }
}
