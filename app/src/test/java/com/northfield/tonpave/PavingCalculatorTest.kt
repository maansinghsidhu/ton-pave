package com.northfield.tonpave

import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.PavementLayerSpec
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.PricingAndHaulSpec
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.TruckType
import com.northfield.tonpave.domain.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class PavingCalculatorTest {

    @Test
    fun `composite geometry calculates rectangle trapezoid and turnaround accurately`() {
        val quote = PavingQuote(
            id = "q1",
            title = "Test Driveway",
            clientName = "Jane",
            clientAddress = "100 Main",
            updatedAtEpochMs = 1L,
            unitSystem = UnitSystem.IMPERIAL,
            segments = listOf(
                DrivewaySegment("s1", "Main", SegmentShape.RECTANGLE, lengthFt = 50.0, widthFt = 16.0),
                DrivewaySegment(
                    "s2",
                    "Apron",
                    SegmentShape.TRAPEZOID_APRON,
                    lengthFt = 10.0,
                    widthFt = 16.0,
                    flareWidthFt = 24.0,
                    includeSawCutJoint = true,
                ),
                DrivewaySegment(
                    "s3",
                    "Turnaround",
                    SegmentShape.HAMMERHEAD_TURNAROUND,
                    lengthFt = 20.0,
                    widthFt = 18.0,
                    turnaroundRadiusFt = 10.0,
                ),
            ),
            layerSpec = PavementLayerSpec(
                subBaseEnabled = true,
                subBaseThicknessIn = 6.0,
                gravelDensityLbPerCuFt = 120.0,
                gravelCompactionSwellPct = 20.0,
                binderEnabled = true,
                binderThicknessIn = 2.0,
                wearingThicknessIn = 1.5,
                hmaDensityLbPerCuFt = 145.0,
                asphaltWasteFactorPct = 5.0,
                tackCoatRateGalPerSqYd = 0.05,
            ),
            pricingSpec = PricingAndHaulSpec(),
            warrantyNotes = "12 months",
            drainageDisclaimer = "2% slope",
        )

        val result = PavingCalculator.calculate(quote)
        val expectedArea = (50.0 * 16.0) + (10.0 * (16.0 + 24.0) / 2.0) + (20.0 * 18.0 + 0.5 * PI * 100.0)
        assertEquals(expectedArea, result.totalAreaSqFt, 0.01)
        assertEquals(expectedArea / 9.0, result.totalAreaSqYd, 0.01)
        assertEquals(24.0, result.sawCutLinearFt, 0.01)

        // Subbase compacted = area * 0.5 * 120 / 2000; loose = compacted * 1.20
        val expectedCompacted = (expectedArea * 0.5 * 120.0) / 2000.0
        assertEquals(expectedCompacted, result.subBaseCompactedTons, 0.01)
        assertEquals(expectedCompacted * 1.20, result.subBaseLooseTons, 0.01)

        // HMA binder + wearing = 3.5 in total
        val expectedHma = ((expectedArea * (3.5 / 12.0) * 145.0) / 2000.0) * 1.05
        assertEquals(expectedHma, result.totalHmaTons, 0.01)
        assertTrue(result.tackCoatGallons > 0.0)
        assertTrue(result.totalSingleAxleLoads >= result.totalTriAxleLoads)
    }

    @Test
    fun `negative and non-finite inputs sanitize safely without NaN`() {
        val quote = PavingQuote(
            id = "q_bad",
            title = "Bad Inputs",
            clientName = "",
            clientAddress = "",
            updatedAtEpochMs = 1L,
            segments = listOf(
                DrivewaySegment(
                    "s1",
                    "Invalid",
                    SegmentShape.RECTANGLE,
                    lengthFt = Double.NaN,
                    widthFt = -10.0,
                ),
            ),
            layerSpec = PavementLayerSpec(
                subBaseThicknessIn = -4.0,
                wearingThicknessIn = Double.POSITIVE_INFINITY,
                hmaDensityLbPerCuFt = -5.0,
            ),
            pricingSpec = PricingAndHaulSpec(selectedTruckType = TruckType.SINGLE_AXLE),
            warrantyNotes = "",
            drainageDisclaimer = "",
        )

        val result = PavingCalculator.calculate(quote)
        assertEquals(0.0, result.totalAreaSqFt, 0.001)
        assertEquals(0.0, result.totalHmaTons, 0.001)
        assertEquals(0.0, result.clientTotal, 0.001)
        assertEquals(0, result.totalSingleAxleLoads)
    }
}
