package com.northfield.tonpave.domain

import java.util.Locale

object DispatchFormatter {

    fun buildPlainTextDispatch(
        quote: PavingQuote,
        estimate: PavingEstimateResult,
        contractorCompany: String,
    ): String {
        val isMetric = quote.unitSystem == UnitSystem.METRIC
        val areaLabel = if (isMetric) {
            String.format(Locale.US, "%.1f m²", estimate.totalAreaSqM)
        } else {
            String.format(Locale.US, "%.0f sq ft (%.1f sq yd)", estimate.totalAreaSqFt, estimate.totalAreaSqYd)
        }
        val weightFactor = if (isMetric) PavingCalculator.SHORT_TON_TO_METRIC_TONNE else 1.0
        val weightUnit = if (isMetric) "t" else "tons"
        val volFactor = if (isMetric) PavingCalculator.GALLONS_TO_LITERS else 1.0
        val volUnit = if (isMetric) "L" else "gal"

        return buildString {
            appendLine("=== TONPAVE QUARRY & HAUL DISPATCH ===")
            if (contractorCompany.isNotBlank()) {
                appendLine("Contractor: $contractorCompany")
            }
            appendLine("Bid: ${quote.title}")
            if (quote.clientName.isNotBlank()) {
                appendLine("Client: ${quote.clientName}")
            }
            if (quote.clientAddress.isNotBlank()) {
                appendLine("Site: ${quote.clientAddress}")
            }
            appendLine("Total Paved Area: $areaLabel")
            appendLine(
                String.format(
                    Locale.US,
                    "Saw-Cut Tie-In: %.1f %s",
                    estimate.sawCutLinearFt * if (isMetric) PavingCalculator.FEET_TO_METERS else 1.0,
                    if (isMetric) "m" else "ft",
                ),
            )
            appendLine()
            appendLine("MATERIAL ORDER:")
            appendLine(
                String.format(
                    Locale.US,
                    "- HMA Total: %.2f %s (Binder: %.2f, Wearing: %.2f @ %.1f lb/cu ft)",
                    estimate.totalHmaTons * weightFactor,
                    weightUnit,
                    estimate.binderHmaTons * weightFactor,
                    estimate.wearingHmaTons * weightFactor,
                    quote.layerSpec.hmaDensityLbPerCuFt,
                ),
            )
            appendLine(
                String.format(
                    Locale.US,
                    "- Gravel Base Loose: %.2f %s (Compacted: %.2f %s, Swell: %.0f%%)",
                    estimate.subBaseLooseTons * weightFactor,
                    weightUnit,
                    estimate.subBaseCompactedTons * weightFactor,
                    weightUnit,
                    quote.layerSpec.gravelCompactionSwellPct,
                ),
            )
            appendLine(
                String.format(
                    Locale.US,
                    "- Tack Coat Emulsion: %.1f %s",
                    estimate.tackCoatGallons * volFactor,
                    volUnit,
                ),
            )
            appendLine()
            appendLine("TRUCKING SCHEDULE:")
            appendLine(
                "- 10-Ton Single Axle: ${estimate.totalSingleAxleLoads} loads " +
                    "(HMA ${estimate.singleAxleHmaLoads} / Base ${estimate.singleAxleGravelLoads})",
            )
            appendLine(
                "- 20-Ton Tri-Axle: ${estimate.totalTriAxleLoads} loads " +
                    "(HMA ${estimate.triAxleHmaLoads} / Base ${estimate.triAxleGravelLoads})",
            )
            appendLine(String.format(Locale.US, "Client Total Bid: $%,.2f", estimate.clientTotal))
        }
    }

    fun buildCsvExport(
        quote: PavingQuote,
        estimate: PavingEstimateResult,
    ): String = buildString {
        appendLine(CsvSanitizer.formatRow(listOf("Section", "Item", "Quantity", "Unit", "AmountUSD")))
        appendLine(CsvSanitizer.formatRow(listOf("Job", "Title", quote.title, "", "")))
        appendLine(CsvSanitizer.formatRow(listOf("Job", "Client", quote.clientName, "", "")))
        appendLine(CsvSanitizer.formatRow(listOf("Job", "Address", quote.clientAddress, "", "")))

        estimate.segmentResults.forEach { seg ->
            appendLine(
                CsvSanitizer.formatRow(
                    listOf(
                        "Segment",
                        seg.label,
                        String.format(Locale.US, "%.2f", seg.areaSqFt),
                        "sq ft",
                        "",
                    ),
                ),
            )
        }

        appendLine(
            CsvSanitizer.formatRow(
                listOf(
                    "Materials",
                    "HMA Binder + Wearing",
                    String.format(Locale.US, "%.2f", estimate.totalHmaTons),
                    "short tons",
                    String.format(Locale.US, "%.2f", estimate.hmaMaterialCost),
                ),
            ),
        )
        appendLine(
            CsvSanitizer.formatRow(
                listOf(
                    "Materials",
                    "Crushed Gravel Sub-Base (Loose)",
                    String.format(Locale.US, "%.2f", estimate.subBaseLooseTons),
                    "short tons",
                    String.format(Locale.US, "%.2f", estimate.gravelMaterialCost),
                ),
            ),
        )
        appendLine(
            CsvSanitizer.formatRow(
                listOf(
                    "Materials",
                    "Tack Coat Emulsion",
                    String.format(Locale.US, "%.1f", estimate.tackCoatGallons),
                    "gal",
                    String.format(Locale.US, "%.2f", estimate.tackMaterialCost),
                ),
            ),
        )
        appendLine(
            CsvSanitizer.formatRow(
                listOf(
                    "Haulage",
                    quote.pricingSpec.selectedTruckType.name,
                    if (quote.pricingSpec.selectedTruckType == TruckType.TRI_AXLE) {
                        estimate.totalTriAxleLoads
                    } else {
                        estimate.totalSingleAxleLoads
                    },
                    "loads",
                    String.format(Locale.US, "%.2f", estimate.activeHaulCost),
                ),
            ),
        )
        appendLine(
            CsvSanitizer.formatRow(
                listOf(
                    "Labor",
                    "Paving Crew & Mobilization",
                    String.format(Locale.US, "%.1f", estimate.totalAreaSqFt),
                    "sq ft",
                    String.format(Locale.US, "%.2f", estimate.laborAndMobCost),
                ),
            ),
        )
        appendLine(
            CsvSanitizer.formatRow(
                listOf(
                    "Summary",
                    "Client Total Bid",
                    "",
                    "USD",
                    String.format(Locale.US, "%.2f", estimate.clientTotal),
                ),
            ),
        )
    }
}
