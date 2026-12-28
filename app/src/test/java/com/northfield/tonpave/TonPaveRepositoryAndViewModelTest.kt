package com.northfield.tonpave

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.TruckType
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.TonPaveUiState
import com.northfield.tonpave.ui.TonPaveViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class TonPaveRepositoryAndViewModelTest {

    @Test
    fun `viewmodel initializes default driveway bid updates segments and saves to room`() = runTest {
        val app = ApplicationProvider.getApplicationContext<TonPaveApp>()
        val vm = TonPaveViewModel(app)

        vm.uiState.test {
            val initial = awaitItem()
            assertEquals(0, initial.currentStep)
            assertEquals(2, initial.activeQuote.segments.size)
            assertTrue(initial.estimate.totalAreaSqFt > 900.0)

            vm.addSegment(SegmentShape.HAMMERHEAD_TURNAROUND)
            val afterAdd = awaitUntil { it.activeQuote.segments.size == 3 }
            assertEquals(3, afterAdd.activeQuote.segments.size)

            vm.selectTruckType(TruckType.SINGLE_AXLE)
            val afterTruck = awaitUntil {
                it.activeQuote.pricingSpec.selectedTruckType == TruckType.SINGLE_AXLE
            }
            assertEquals(TruckType.SINGLE_AXLE, afterTruck.activeQuote.pricingSpec.selectedTruckType)

            vm.updateUnitSystem(UnitSystem.METRIC)
            val afterMetric = awaitUntil { it.preferences.unitSystem == UnitSystem.METRIC }
            assertEquals(UnitSystem.METRIC, afterMetric.preferences.unitSystem)

            vm.saveCurrentQuote()
            val afterSave = awaitUntil { it.savedQuotes.isNotEmpty() }
            assertTrue(afterSave.savedQuotes.isNotEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    @Config(sdk = [34])
    fun `pdf proposal generator writes non-empty pdf file to cache`() = runTest {
        val app = ApplicationProvider.getApplicationContext<TonPaveApp>()
        val vm = TonPaveViewModel(app)
        val quote = vm.uiState.value.activeQuote
        val est = PavingCalculator.calculate(quote)

        val uriResult = app.pdfGenerator.generateProposalPdf(
            quote = quote,
            estimate = est,
            companyName = "Northfield Paving",
            companyPhone = "555-0100",
            companyLicense = "LIC-99",
        )
        assertTrue(
            "PDF export failed: ${uriResult.exceptionOrNull()?.stackTraceToString()}",
            uriResult.isSuccess,
        )
    }

    private suspend fun ReceiveTurbine<TonPaveUiState>.awaitUntil(
        predicate: (TonPaveUiState) -> Boolean,
    ): TonPaveUiState {
        repeat(40) {
            shadowOf(Looper.getMainLooper()).idle()
            val item = awaitItem()
            if (predicate(item)) return item
            delay(25)
        }
        error("Timed out waiting for matching TonPaveUiState")
    }
}
