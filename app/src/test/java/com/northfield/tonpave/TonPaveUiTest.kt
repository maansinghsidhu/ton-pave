package com.northfield.tonpave

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.northfield.tonpave.ui.TonPaveRoot
import com.northfield.tonpave.ui.TonPaveViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TonPaveUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `step guided estimator renders and navigates across all 4 steps`() {
        val app = ApplicationProvider.getApplicationContext<TonPaveApp>()
        val viewModel = TonPaveViewModel(app)

        composeRule.setContent {
            TonPaveRoot(
                viewModel = viewModel,
                onShareText = { _, _ -> },
                onShareFile = { _, _, _ -> },
            )
        }

        composeRule.onNodeWithTag("canvas_driveway_blueprint").assertIsDisplayed()
        composeRule.onNodeWithTag("kpi_hma_tons").assertIsDisplayed()

        composeRule.onNodeWithTag("step_tab_1").performClick()
        composeRule.onNodeWithTag("canvas_layer_stack").assertIsDisplayed()

        composeRule.onNodeWithTag("step_tab_2").performClick()
        composeRule.onNodeWithTag("card_truck_tri").assertIsDisplayed()

        composeRule.onNodeWithTag("step_tab_3").performClick()
        composeRule.onNodeWithTag("card_live_pdf_preview").assertIsDisplayed()
    }

    @Test
    fun `settings modal toggles pro preview mode`() {
        val app = ApplicationProvider.getApplicationContext<TonPaveApp>()
        val viewModel = TonPaveViewModel(app)

        composeRule.setContent {
            TonPaveRoot(
                viewModel = viewModel,
                onShareText = { _, _ -> },
                onShareFile = { _, _, _ -> },
            )
        }

        composeRule.onNodeWithTag("btn_settings").performClick()
        composeRule.onNodeWithTag("sheet_settings").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_qa_pro_preview").performClick()
    }
}
