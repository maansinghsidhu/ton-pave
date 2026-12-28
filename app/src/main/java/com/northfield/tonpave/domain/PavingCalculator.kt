package com.northfield.tonpave.domain

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.max

object PavingCalculator {

    private const val SQ_FT_PER_SQ_YD = 9.0
    private const val SQ_M_PER_SQ_FT = 0.09290304
    private const val LB_PER_SHORT_TON = 2000.0
    private const val INCHES_PER_FOOT = 12.0
    private const val TACK_COAT_USD_PER_GAL = 6.50
    private const val SEALCOAT_USD_PER_SQ_FT = 0.28
    const val SHORT_TON_TO_METRIC_TONNE = 0.90718474
    const val GALLONS_TO_LITERS = 3.785411784
    const val FEET_TO_METERS = 0.3048
    const val INCHES_TO_MM = 25.4

    fun calculate(quote: PavingQuote): PavingEstimateResult {
        val segmentResults = quote.segments.map { seg ->
            val area = computeSegmentAreaSqFt(seg)
            val sawCut = computeSegmentSawCutFt(seg)
            SegmentResult(
                segmentId = seg.id,
                label = seg.label,
                areaSqFt = area,
                sawCutLinearFt = sawCut,
            )
        }

        val totalAreaSqFt = segmentResults.sumOf { it.areaSqFt }
        val totalAreaSqYd = totalAreaSqFt / SQ_FT_PER_SQ_YD
        val totalAreaSqM = totalAreaSqFt * SQ_M_PER_SQ_FT
        val sawCutLinearFt = segmentResults.sumOf { it.sawCutLinearFt }

        val layer = quote.layerSpec
        val gravelDensity = sanitizePositive(layer.gravelDensityLbPerCuFt, 125.0).coerceIn(60.0, 180.0)
        val swellPct = sanitizeNonNegative(layer.gravelCompactionSwellPct).coerceIn(0.0, 60.0)
        val hmaDensity = sanitizePositive(layer.hmaDensityLbPerCuFt, 145.0).coerceIn(80.0, 180.0)
        val wastePct = sanitizeNonNegative(layer.asphaltWasteFactorPct).coerceIn(0.0, 35.0)

        val subBaseIn = if (layer.subBaseEnabled) sanitizeNonNegative(layer.subBaseThicknessIn) else 0.0
        val subBaseCuFt = totalAreaSqFt * (subBaseIn / INCHES_PER_FOOT)
        val subBaseCompactedTons = (subBaseCuFt * gravelDensity) / LB_PER_SHORT_TON
        val subBaseLooseTons = subBaseCompactedTons * (1.0 + swellPct / 100.0)

        val binderIn = if (layer.binderEnabled) sanitizeNonNegative(layer.binderThicknessIn) else 0.0
        val binderCuFt = totalAreaSqFt * (binderIn / INCHES_PER_FOOT)
        val binderHmaTons = ((binderCuFt * hmaDensity) / LB_PER_SHORT_TON) * (1.0 + wastePct / 100.0)

        val wearingIn = sanitizeNonNegative(layer.wearingThicknessIn)
        val wearingCuFt = totalAreaSqFt * (wearingIn / INCHES_PER_FOOT)
        val wearingHmaTons = ((wearingCuFt * hmaDensity) / LB_PER_SHORT_TON) * (1.0 + wastePct / 100.0)

        val totalHmaTons = binderHmaTons + wearingHmaTons

        val tackRate = sanitizeNonNegative(layer.tackCoatRateGalPerSqYd)
        val tackCoatGallons = if (layer.binderEnabled && binderIn > 0.0 && wearingIn > 0.0) {
            totalAreaSqYd * tackRate
        } else {
            0.0
        }

        val pricing = quote.pricingSpec
        val singleCap = sanitizePositive(pricing.singleAxleCapacityTons, 10.0)
        val triCap = sanitizePositive(pricing.triAxleCapacityTons, 20.0)

        val singleAxleHmaLoads = if (totalHmaTons > 0.0) ceil(totalHmaTons / singleCap).toInt() else 0
        val singleAxleGravelLoads = if (subBaseLooseTons > 0.0) ceil(subBaseLooseTons / singleCap).toInt() else 0
        val totalSingleAxleLoads = singleAxleHmaLoads + singleAxleGravelLoads
        val singleAxleHaulCost = totalSingleAxleLoads * sanitizeNonNegative(pricing.singleAxleHaulFeePerLoad)

        val triAxleHmaLoads = if (totalHmaTons > 0.0) ceil(totalHmaTons / triCap).toInt() else 0
        val triAxleGravelLoads = if (subBaseLooseTons > 0.0) ceil(subBaseLooseTons / triCap).toInt() else 0
        val totalTriAxleLoads = triAxleHmaLoads + triAxleGravelLoads
        val triAxleHaulCost = totalTriAxleLoads * sanitizeNonNegative(pricing.triAxleHaulFeePerLoad)

        val recommendedTruckType = if (
            totalTriAxleLoads > 0 &&
            (triAxleHaulCost <= singleAxleHaulCost || (totalHmaTons + subBaseLooseTons) > singleCap * 1.5)
        ) {
            TruckType.TRI_AXLE
        } else {
            TruckType.SINGLE_AXLE
        }

        val activeHaulCost = when (pricing.selectedTruckType) {
            TruckType.SINGLE_AXLE -> singleAxleHaulCost
            TruckType.TRI_AXLE -> triAxleHaulCost
        }

        val hmaMaterialCost = totalHmaTons * sanitizeNonNegative(pricing.hmaRatePerTon)
        val gravelMaterialCost = subBaseLooseTons * sanitizeNonNegative(pricing.gravelRatePerTon)
        val tackMaterialCost = tackCoatGallons * TACK_COAT_USD_PER_GAL
        val totalMaterialCost = hmaMaterialCost + gravelMaterialCost + tackMaterialCost

        val mobFee = if (totalAreaSqFt > 0.0) sanitizeNonNegative(pricing.mobilizationFee) else 0.0
        val laborAndMobCost = (totalAreaSqFt * sanitizeNonNegative(pricing.laborAndEquipmentRatePerSqFt)) + mobFee

        val directCost = totalMaterialCost + activeHaulCost + laborAndMobCost
        val marginAmount = directCost * (sanitizeNonNegative(pricing.targetMarginPct) / 100.0)
        val subtotalBeforeTax = directCost + marginAmount
        val taxAmount = subtotalBeforeTax * (sanitizeNonNegative(pricing.taxRatePct) / 100.0)
        val sealcoatAddonAmount = if (layer.includeSealcoatOption) totalAreaSqFt * SEALCOAT_USD_PER_SQ_FT else 0.0
        val clientTotal = subtotalBeforeTax + taxAmount
        val pricePerSqFt = if (totalAreaSqFt > 0.0) clientTotal / totalAreaSqFt else 0.0

        return PavingEstimateResult(
            segmentResults = segmentResults,
            totalAreaSqFt = totalAreaSqFt,
            totalAreaSqYd = totalAreaSqYd,
            totalAreaSqM = totalAreaSqM,
            sawCutLinearFt = sawCutLinearFt,
            subBaseCompactedTons = subBaseCompactedTons,
            subBaseLooseTons = subBaseLooseTons,
            binderHmaTons = binderHmaTons,
            wearingHmaTons = wearingHmaTons,
            totalHmaTons = totalHmaTons,
            tackCoatGallons = tackCoatGallons,
            singleAxleHmaLoads = singleAxleHmaLoads,
            singleAxleGravelLoads = singleAxleGravelLoads,
            totalSingleAxleLoads = totalSingleAxleLoads,
            singleAxleHaulCost = singleAxleHaulCost,
            triAxleHmaLoads = triAxleHmaLoads,
            triAxleGravelLoads = triAxleGravelLoads,
            totalTriAxleLoads = totalTriAxleLoads,
            triAxleHaulCost = triAxleHaulCost,
            recommendedTruckType = recommendedTruckType,
            activeHaulCost = activeHaulCost,
            hmaMaterialCost = hmaMaterialCost,
            gravelMaterialCost = gravelMaterialCost,
            tackMaterialCost = tackMaterialCost,
            totalMaterialCost = totalMaterialCost,
            laborAndMobCost = laborAndMobCost,
            directCost = directCost,
            marginAmount = marginAmount,
            taxAmount = taxAmount,
            sealcoatAddonAmount = sealcoatAddonAmount,
            clientTotal = clientTotal,
            pricePerSqFt = pricePerSqFt,
        )
    }

    fun computeSegmentAreaSqFt(segment: DrivewaySegment): Double {
        val length = sanitizeNonNegative(segment.lengthFt)
        val width = sanitizeNonNegative(segment.widthFt)
        val flare = sanitizeNonNegative(segment.flareWidthFt)
        val radius = sanitizeNonNegative(segment.turnaroundRadiusFt)

        return when (segment.shape) {
            SegmentShape.RECTANGLE -> length * width
            SegmentShape.TRAPEZOID_APRON -> length * ((width + flare) / 2.0)
            SegmentShape.HAMMERHEAD_TURNAROUND -> (length * width) + (0.5 * PI * radius * radius)
        }
    }

    fun computeSegmentSawCutFt(segment: DrivewaySegment): Double {
        if (!segment.includeSawCutJoint) return 0.0
        val width = sanitizeNonNegative(segment.widthFt)
        val flare = sanitizeNonNegative(segment.flareWidthFt)
        return when (segment.shape) {
            SegmentShape.RECTANGLE -> width
            SegmentShape.TRAPEZOID_APRON -> max(width, flare)
            SegmentShape.HAMMERHEAD_TURNAROUND -> width
        }
    }

    fun defaultQuarryMixPresets(): List<QuarryMixPreset> = listOf(
        QuarryMixPreset(
            id = "mix_dense_95",
            name = "Dense-Graded Surface (9.5mm)",
            materialType = "HMA",
            densityLbPerCuFt = 145.0,
            swellPct = 5.0,
            ratePerTon = 115.0,
        ),
        QuarryMixPreset(
            id = "mix_binder_19",
            name = "Heavy Duty Binder (19.0mm)",
            materialType = "HMA",
            densityLbPerCuFt = 148.0,
            swellPct = 5.0,
            ratePerTon = 108.0,
        ),
        QuarryMixPreset(
            id = "mix_warm_driveway",
            name = "Warm-Mix Driveway Spec",
            materialType = "HMA",
            densityLbPerCuFt = 142.0,
            swellPct = 5.0,
            ratePerTon = 112.0,
        ),
        QuarryMixPreset(
            id = "mix_porous",
            name = "Open-Graded Porous Asphalt",
            materialType = "HMA",
            densityLbPerCuFt = 132.0,
            swellPct = 6.0,
            ratePerTon = 128.0,
        ),
        QuarryMixPreset(
            id = "mix_abc_limestone",
            name = "ABC Crushed Limestone Base",
            materialType = "GRAVEL",
            densityLbPerCuFt = 128.0,
            swellPct = 20.0,
            ratePerTon = 32.0,
        ),
        QuarryMixPreset(
            id = "mix_recycled_concrete",
            name = "Crushed Recycled Concrete (RCA)",
            materialType = "GRAVEL",
            densityLbPerCuFt = 118.0,
            swellPct = 22.0,
            ratePerTon = 26.0,
        ),
    )

    private fun sanitizeNonNegative(value: Double): Double =
        if (value.isFinite() && value > 0.0) value else 0.0

    private fun sanitizePositive(value: Double, fallback: Double): Double =
        if (value.isFinite() && value > 0.0) value else fallback
}
