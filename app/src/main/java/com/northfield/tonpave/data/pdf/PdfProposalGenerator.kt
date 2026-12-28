package com.northfield.tonpave.data.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.TruckType
import com.northfield.tonpave.domain.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfProposalGenerator(private val context: Context) {

    suspend fun generateProposalPdf(
        quote: PavingQuote,
        estimate: PavingEstimateResult,
        companyName: String,
        companyPhone: String,
        companyLicense: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "proposals").apply { mkdirs() }
            val safeId = quote.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(dir, "TonPave_Proposal_$safeId.pdf")

            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                drawProposalPage(
                    canvas = canvas,
                    quote = quote,
                    estimate = estimate,
                    companyName = companyName,
                    companyPhone = companyPhone,
                    companyLicense = companyLicense,
                )

                document.finishPage(page)
                FileOutputStream(file).use { out ->
                    document.writeTo(out)
                }
            } finally {
                document.close()
            }

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        }
    }

    suspend fun writeCsvToCache(
        quoteId: String,
        csvContent: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "proposals").apply { mkdirs() }
            val safeId = quoteId.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(dir, "TonPave_Breakdown_$safeId.csv")
            file.writeText(csvContent, Charsets.UTF_8)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        }
    }

    private fun drawProposalPage(
        canvas: android.graphics.Canvas,
        quote: PavingQuote,
        estimate: PavingEstimateResult,
        companyName: String,
        companyPhone: String,
        companyLicense: String,
    ) {
        val headerBg = Paint().apply { color = Color.rgb(22, 23, 25) }
        val amberBar = Paint().apply { color = Color.rgb(229, 152, 25) }
        val cardBg = Paint().apply { color = Color.rgb(242, 243, 244) }
        val rulePaint = Paint().apply {
            color = Color.rgb(200, 205, 212)
            strokeWidth = 1f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 224, 230)
            textSize = 9.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 23, 25)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 50, 58)
            textSize = 9.5f
        }
        val monoBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 23, 25)
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val amberLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(143, 87, 0)
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Top Asphalt Banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 86f, headerBg)
        canvas.drawRect(0f, 86f, PAGE_WIDTH.toFloat(), 91f, amberBar)

        canvas.drawText(companyName.ifBlank { "TonPave Paving Proposal" }, 36f, 34f, titlePaint)
        canvas.drawText("$companyPhone  |  $companyLicense", 36f, 52f, subHeaderPaint)
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(quote.updatedAtEpochMs))
        canvas.drawText("ASPHALT PAVING PROPOSAL  •  $dateStr", 36f, 70f, subHeaderPaint)

        var y = 114f
        // Job & Client Block
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 58f, cardBg)
        canvas.drawText("PROJECT & CLIENT", 48f, y + 18f, amberLabelPaint)
        canvas.drawText(quote.title, 48f, y + 34f, sectionPaint)
        val clientLine = buildString {
            if (quote.clientName.isNotBlank()) append(quote.clientName)
            if (quote.clientName.isNotBlank() && quote.clientAddress.isNotBlank()) append(" — ")
            if (quote.clientAddress.isNotBlank()) append(quote.clientAddress)
        }.ifBlank { "Residential / Light Commercial Driveway Paving" }
        canvas.drawText(clientLine, 48f, y + 49f, bodyPaint)
        y += 76f

        // Geometry & Layer Summary
        val isMetric = quote.unitSystem == UnitSystem.METRIC
        val areaText = if (isMetric) {
            String.format(Locale.US, "%.1f m² (%.1f sq yd)", estimate.totalAreaSqM, estimate.totalAreaSqYd)
        } else {
            String.format(Locale.US, "%.0f sq ft (%.1f sq yd)", estimate.totalAreaSqFt, estimate.totalAreaSqYd)
        }
        canvas.drawText("DRIVEWAY GEOMETRY & LAYER SPECIFICATION", 36f, y, sectionPaint)
        y += 12f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, rulePaint)
        y += 16f

        canvas.drawText("Total Paved Area: $areaText", 36f, y, bodyPaint)
        canvas.drawText(
            String.format(Locale.US, "Saw-Cut / Butt-Joint Tie-In: %.1f ft", estimate.sawCutLinearFt),
            330f,
            y,
            bodyPaint,
        )
        y += 16f

        estimate.segmentResults.take(5).forEach { seg ->
            canvas.drawText("• ${seg.label}", 44f, y, bodyPaint)
            canvas.drawText(
                String.format(Locale.US, "%.0f sq ft", seg.areaSqFt),
                420f,
                y,
                monoBoldPaint,
            )
            y += 14f
        }

        y += 8f
        val weightFactor = if (isMetric) PavingCalculator.SHORT_TON_TO_METRIC_TONNE else 1.0
        val weightUnit = if (isMetric) "t" else "tons"

        canvas.drawText("MATERIAL TONNAGE & HAUL SCHEDULE", 36f, y, sectionPaint)
        y += 12f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, rulePaint)
        y += 16f

        val layers = quote.layerSpec
        val specLines = listOf(
            String.format(
                Locale.US,
                "Wearing Course (%.2f in @ %.0f lb/cu ft)",
                layers.wearingThicknessIn,
                layers.hmaDensityLbPerCuFt,
            ) to String.format(Locale.US, "%.2f %s", estimate.wearingHmaTons * weightFactor, weightUnit),
            String.format(
                Locale.US,
                "Binder Course (%.2f in)",
                if (layers.binderEnabled) layers.binderThicknessIn else 0.0,
            ) to String.format(Locale.US, "%.2f %s", estimate.binderHmaTons * weightFactor, weightUnit),
            String.format(
                Locale.US,
                "Crushed Gravel Base (%.1f in + %.0f%% swell)",
                if (layers.subBaseEnabled) layers.subBaseThicknessIn else 0.0,
                layers.gravelCompactionSwellPct,
            ) to String.format(Locale.US, "%.2f %s", estimate.subBaseLooseTons * weightFactor, weightUnit),
            "Tack Coat Emulsion" to String.format(Locale.US, "%.1f gal", estimate.tackCoatGallons),
            "Scheduled Haul (${
                if (quote.pricingSpec.selectedTruckType == TruckType.TRI_AXLE) "20-Ton Tri-Axle" else "10-Ton Single"
            })" to "${
                if (quote.pricingSpec.selectedTruckType == TruckType.TRI_AXLE) {
                    estimate.totalTriAxleLoads
                } else {
                    estimate.totalSingleAxleLoads
                }
            } loads",
        )
        specLines.forEach { (label, valStr) ->
            canvas.drawText(label, 44f, y, bodyPaint)
            canvas.drawText(valStr, 420f, y, monoBoldPaint)
            y += 16f
        }

        y += 12f
        canvas.drawText("ITEMIZED PROPOSAL INVESTMENT", 36f, y, sectionPaint)
        y += 12f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, rulePaint)
        y += 16f

        val costLines = listOf(
            "Asphalt, Aggregate Base & Tack Materials" to
                String.format(Locale.US, "$%,.2f", estimate.totalMaterialCost),
            "Dump Truck Haulage & Delivery" to
                String.format(Locale.US, "$%,.2f", estimate.activeHaulCost),
            "Grading, Paving Crew, Rolling & Mobilization" to
                String.format(Locale.US, "$%,.2f", estimate.laborAndMobCost + estimate.marginAmount),
            "Estimated Sales Tax" to
                String.format(Locale.US, "$%,.2f", estimate.taxAmount),
        )
        costLines.forEach { (label, valStr) ->
            canvas.drawText(label, 44f, y, bodyPaint)
            canvas.drawText(valStr, 440f, y, monoBoldPaint)
            y += 16f
        }

        y += 6f
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 36f, headerBg)
        val totalLabelPaint = Paint(titlePaint).apply { textSize = 12f }
        val totalValPaint = Paint(titlePaint).apply {
            color = Color.rgb(245, 172, 47)
            textSize = 14f
        }
        canvas.drawText("TOTAL PROPOSAL PRICE", 48f, y + 23f, totalLabelPaint)
        canvas.drawText(String.format(Locale.US, "$%,.2f", estimate.clientTotal), 430f, y + 23f, totalValPaint)
        y += 50f

        if (quote.layerSpec.includeSealcoatOption) {
            canvas.drawText(
                String.format(
                    Locale.US,
                    "Optional 60-Day Cured Sealcoat Package Add-On: $%,.2f",
                    estimate.sealcoatAddonAmount,
                ),
                36f,
                y,
                amberLabelPaint,
            )
            y += 20f
        }

        canvas.drawText("WARRANTY & DRAINAGE DISCLAIMERS", 36f, y, sectionPaint)
        y += 14f
        y = drawWrappedText(canvas, "Warranty: ${quote.warrantyNotes}", 36f, y, 520f, bodyPaint)
        y += 8f
        y = drawWrappedText(canvas, "Drainage: ${quote.drainageDisclaimer}", 36f, y, 520f, bodyPaint)

        val sigY = PAGE_HEIGHT - 72f
        canvas.drawLine(36f, sigY, 260f, sigY, rulePaint)
        canvas.drawLine(320f, sigY, PAGE_WIDTH - 36f, sigY, rulePaint)
        canvas.drawText("Client Acceptance Signature", 36f, sigY + 14f, bodyPaint)
        canvas.drawText("Date", 320f, sigY + 14f, bodyPaint)
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
    ): Float {
        var y = startY
        val words = text.split(Regex("\\s+"))
        var line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line.toString(), x, y, paint)
                y += 13f
                line = StringBuilder(word)
                if (y > PAGE_HEIGHT - 95f) break
            } else {
                line = StringBuilder(candidate)
            }
        }
        if (line.isNotEmpty() && y <= PAGE_HEIGHT - 95f) {
            canvas.drawText(line.toString(), x, y, paint)
            y += 13f
        }
        return y
    }

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
    }
}
