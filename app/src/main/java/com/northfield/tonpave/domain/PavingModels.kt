package com.northfield.tonpave.domain

import kotlinx.serialization.Serializable

@Serializable
enum class UnitSystem {
    IMPERIAL,
    METRIC,
}

@Serializable
enum class SegmentShape {
    RECTANGLE,
    TRAPEZOID_APRON,
    HAMMERHEAD_TURNAROUND,
}

@Serializable
enum class TruckType {
    SINGLE_AXLE,
    TRI_AXLE,
}

@Serializable
enum class ThemeModePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
data class DrivewaySegment(
    val id: String,
    val label: String,
    val shape: SegmentShape,
    val lengthFt: Double,
    val widthFt: Double,
    val flareWidthFt: Double = 0.0,
    val turnaroundRadiusFt: Double = 0.0,
    val includeSawCutJoint: Boolean = false,
)

@Serializable
data class PavementLayerSpec(
    val subBaseEnabled: Boolean = true,
    val subBaseThicknessIn: Double = 6.0,
    val gravelDensityLbPerCuFt: Double = 125.0,
    val gravelCompactionSwellPct: Double = 20.0,
    val binderEnabled: Boolean = true,
    val binderThicknessIn: Double = 2.0,
    val wearingThicknessIn: Double = 1.5,
    val hmaDensityLbPerCuFt: Double = 145.0,
    val asphaltWasteFactorPct: Double = 5.0,
    val tackCoatRateGalPerSqYd: Double = 0.05,
    val includeSealcoatOption: Boolean = true,
)

@Serializable
data class PricingAndHaulSpec(
    val hmaRatePerTon: Double = 115.0,
    val gravelRatePerTon: Double = 32.0,
    val laborAndEquipmentRatePerSqFt: Double = 2.40,
    val mobilizationFee: Double = 450.0,
    val singleAxleCapacityTons: Double = 10.0,
    val triAxleCapacityTons: Double = 20.0,
    val singleAxleHaulFeePerLoad: Double = 185.0,
    val triAxleHaulFeePerLoad: Double = 295.0,
    val selectedTruckType: TruckType = TruckType.TRI_AXLE,
    val targetMarginPct: Double = 22.0,
    val taxRatePct: Double = 0.0,
)

@Serializable
data class QuarryMixPreset(
    val id: String,
    val name: String,
    val materialType: String,
    val densityLbPerCuFt: Double,
    val swellPct: Double,
    val ratePerTon: Double,
    val isCustom: Boolean = false,
)

@Serializable
data class PavingQuote(
    val id: String,
    val title: String,
    val clientName: String,
    val clientAddress: String,
    val updatedAtEpochMs: Long,
    val unitSystem: UnitSystem = UnitSystem.IMPERIAL,
    val segments: List<DrivewaySegment>,
    val layerSpec: PavementLayerSpec = PavementLayerSpec(),
    val pricingSpec: PricingAndHaulSpec = PricingAndHaulSpec(),
    val warrantyNotes: String,
    val drainageDisclaimer: String,
    val isSynced: Boolean = false,
)

@Serializable
data class SegmentResult(
    val segmentId: String,
    val label: String,
    val areaSqFt: Double,
    val sawCutLinearFt: Double,
)

@Serializable
data class PavingEstimateResult(
    val segmentResults: List<SegmentResult>,
    val totalAreaSqFt: Double,
    val totalAreaSqYd: Double,
    val totalAreaSqM: Double,
    val sawCutLinearFt: Double,
    val subBaseCompactedTons: Double,
    val subBaseLooseTons: Double,
    val binderHmaTons: Double,
    val wearingHmaTons: Double,
    val totalHmaTons: Double,
    val tackCoatGallons: Double,
    val singleAxleHmaLoads: Int,
    val singleAxleGravelLoads: Int,
    val totalSingleAxleLoads: Int,
    val singleAxleHaulCost: Double,
    val triAxleHmaLoads: Int,
    val triAxleGravelLoads: Int,
    val totalTriAxleLoads: Int,
    val triAxleHaulCost: Double,
    val recommendedTruckType: TruckType,
    val activeHaulCost: Double,
    val hmaMaterialCost: Double,
    val gravelMaterialCost: Double,
    val tackMaterialCost: Double,
    val totalMaterialCost: Double,
    val laborAndMobCost: Double,
    val directCost: Double,
    val marginAmount: Double,
    val taxAmount: Double,
    val sealcoatAddonAmount: Double,
    val clientTotal: Double,
    val pricePerSqFt: Double,
)
