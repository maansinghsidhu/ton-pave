package com.northfield.tonpave

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.TruckType
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.TonPaveViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class TonPaveRepositoryAndViewModelTest {

    @Test
    fun `viewmodel initializes default driveway bid updates segments and saves to room`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<TonPaveApp>()
        val vm = TonPaveViewModel(app)
        val collector = launch(Dispatchers.Main.immediate) {
            vm.uiState.collect {}
        }

        try {
            shadowOf(Looper.getMainLooper()).idle()
            val initial = vm.uiState.value
            assertEquals(0, initial.currentStep)
            assertEquals(2, initial.activeQuote.segments.size)
            assertTrue(initial.estimate.totalAreaSqFt > 900.0)

            vm.addSegment(SegmentShape.HAMMERHEAD_TURNAROUND)
            awaitCondition { vm.uiState.value.activeQuote.segments.size == 3 }
            assertEquals(3, vm.uiState.value.activeQuote.segments.size)

            vm.selectTruckType(TruckType.SINGLE_AXLE)
            awaitCondition {
                vm.uiState.value.activeQuote.pricingSpec.selectedTruckType == TruckType.SINGLE_AXLE
            }
            assertEquals(TruckType.SINGLE_AXLE, vm.uiState.value.activeQuote.pricingSpec.selectedTruckType)

            vm.updateUnitSystem(UnitSystem.METRIC)
            awaitCondition { vm.uiState.value.preferences.unitSystem == UnitSystem.METRIC }
            assertEquals(UnitSystem.METRIC, vm.uiState.value.preferences.unitSystem)

            vm.saveCurrentQuote()
            awaitCondition { vm.uiState.value.savedQuotes.isNotEmpty() }
            assertTrue(vm.uiState.value.savedQuotes.isNotEmpty())
        } finally {
            collector.cancel()
        }
    }

    @Test
    fun `pdf proposal generator writes non-empty pdf file to cache`() = runBlocking {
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
        val safeId = quote.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(app.cacheDir, "proposals/TonPave_Proposal_$safeId.pdf")
        assertTrue(file.exists() && file.length() > 100L)
    }

    private suspend fun awaitCondition(predicate: () -> Boolean) {
        withTimeout(10_000) {
            while (!predicate()) {
                shadowOf(Looper.getMainLooper()).idle()
                delay(20)
            }
        }
    }
}
