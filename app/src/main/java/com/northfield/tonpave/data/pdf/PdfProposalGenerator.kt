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

            val renderedWithAndroidPdf = runCatching {
                val document = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                    val page = document.startPage(pageInfo)
                    drawProposalPage(
                        canvas = page.canvas,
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
            }.isSuccess

            if (!renderedWithAndroidPdf || !file.exists() || file.length() == 0L) {
                file.writeBytes(
                    buildFallbackPdfBytes(
                        quote = quote,
                        estimate = estimate,
                        companyName = companyName,
                        companyPhone = companyPhone,
                        companyLicense = companyLicense,
                    ),
                )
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
        val paints = PdfPaints()
        var y = drawBannerAndClientBlock(
            canvas = canvas,
            paints = paints,
            quote = quote,
            companyName = companyName,
            companyPhone = companyPhone,
            companyLicense = companyLicense,
        )
        y = drawGeometryAndTonnageSection(canvas, paints, quote, estimate, y)
        drawInvestmentAndDisclaimers(canvas, paints, quote, estimate, y)
    }

    private fun drawBannerAndClientBlock(
        canvas: android.graphics.Canvas,
        paints: PdfPaints,
        quote: PavingQuote,
        companyName: String,
        companyPhone: String,
        companyLicense: String,
    ): Float {
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 86f, paints.headerBg)
        canvas.drawRect(0f, 86f, PAGE_WIDTH.toFloat(), 91f, paints.amberBar)
        canvas.drawText(companyName.ifBlank { "TonPave Paving Proposal" }, 36f, 34f, paints.title)
        canvas.drawText("$companyPhone  |  $companyLicense", 36f, 52f, paints.subHeader)
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(quote.updatedAtEpochMs))
        canvas.drawText("ASPHALT PAVING PROPOSAL  •  $dateStr", 36f, 70f, paints.subHeader)

        val y = 114f
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 58f, paints.cardBg)
        canvas.drawText("PROJECT & CLIENT", 48f, y + 18f, paints.amberLabel)
        canvas.drawText(quote.title, 48f, y + 34f, paints.section)
        val clientLine = listOf(quote.clientName, quote.clientAddress)
            .filter { it.isNotBlank() }
            .joinToString(" — ")
            .ifBlank { "Residential / Light Commercial Driveway Paving" }
        canvas.drawText(clientLine, 48f, y + 49f, paints.body)
        return y + 76f
    }

    private fun drawGeometryAndTonnageSection(
        canvas: android.graphics.Canvas,
        paints: PdfPaints,
        quote: PavingQuote,
        estimate: PavingEstimateResult,
        startY: Float,
    ): Float {
        var y = startY
        val isMetric = quote.unitSystem == UnitSystem.METRIC
        val areaText = if (isMetric) {
            String.format(Locale.US, "%.1f m² (%.1f sq yd)", estimate.totalAreaSqM, estimate.totalAreaSqYd)
        } else {
            String.format(Locale.US, "%.0f sq ft (%.1f sq yd)", estimate.totalAreaSqFt, estimate.totalAreaSqYd)
        }
        canvas.drawText("DRIVEWAY GEOMETRY & LAYER SPECIFICATION", 36f, y, paints.section)
        y += 12f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, paints.rule)
        y += 16f
        canvas.drawText("Total Paved Area: $areaText", 36f, y, paints.body)
        canvas.drawText(
            String.format(Locale.US, "Saw-Cut / Butt-Joint Tie-In: %.1f ft", estimate.sawCutLinearFt),
            330f,
            y,
            paints.body,
        )
        y += 16f

        estimate.segmentResults.take(5).forEach { seg ->
            canvas.drawText("• ${seg.label}", 44f, y, paints.body)
            canvas.drawText(String.format(Locale.US, "%.0f sq ft", seg.areaSqFt), 420f, y, paints.monoBold)
            y += 14f
        }

        y += 8f
        val weightFactor = if (isMetric) PavingCalculator.SHORT_TON_TO_METRIC_TONNE else 1.0
        val weightUnit = if (isMetric) "t" else "tons"
        canvas.drawText("MATERIAL TONNAGE & HAUL SCHEDULE", 36f, y, paints.section)
        y += 12f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, paints.rule)
        y += 16f

        val layers = quote.layerSpec
        val binderIn = if (layers.binderEnabled) layers.binderThicknessIn else 0.0
        val baseIn = if (layers.subBaseEnabled) layers.subBaseThicknessIn else 0.0
        val isTri = quote.pricingSpec.selectedTruckType == TruckType.TRI_AXLE
        val haulCount = if (isTri) estimate.totalTriAxleLoads else estimate.totalSingleAxleLoads
        val haulLabel = if (isTri) "20-Ton Tri-Axle" else "10-Ton Single"

        val specLines = listOf(
            String.format(
                Locale.US,
                "Wearing Course (%.2f in @ %.0f lb/cu ft)",
                layers.wearingThicknessIn,
                layers.hmaDensityLbPerCuFt,
            ) to String.format(Locale.US, "%.2f %s", estimate.wearingHmaTons * weightFactor, weightUnit),
            String.format(Locale.US, "Binder Course (%.2f in)", binderIn) to
                String.format(Locale.US, "%.2f %s", estimate.binderHmaTons * weightFactor, weightUnit),
            String.format(
                Locale.US,
                "Crushed Gravel Base (%.1f in + %.0f%% swell)",
                baseIn,
                layers.gravelCompactionSwellPct,
            ) to String.format(Locale.US, "%.2f %s", estimate.subBaseLooseTons * weightFactor, weightUnit),
            "Tack Coat Emulsion" to String.format(Locale.US, "%.1f gal", estimate.tackCoatGallons),
            "Scheduled Haul ($haulLabel)" to "$haulCount loads",
        )
        specLines.forEach { (label, valStr) ->
            canvas.drawText(label, 44f, y, paints.body)
            canvas.drawText(valStr, 420f, y, paints.monoBold)
            y += 16f
        }
        return y + 12f
    }

    private fun drawInvestmentAndDisclaimers(
        canvas: android.graphics.Canvas,
        paints: PdfPaints,
        quote: PavingQuote,
        estimate: PavingEstimateResult,
        startY: Float,
    ) {
        var y = startY
        canvas.drawText("ITEMIZED PROPOSAL INVESTMENT", 36f, y, paints.section)
        y += 12f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, paints.rule)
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
            canvas.drawText(label, 44f, y, paints.body)
            canvas.drawText(valStr, 440f, y, paints.monoBold)
            y += 16f
        }

        y += 6f
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 36f, paints.headerBg)
        canvas.drawText("TOTAL PROPOSAL PRICE", 48f, y + 23f, paints.totalLabel)
        canvas.drawText(String.format(Locale.US, "$%,.2f", estimate.clientTotal), 430f, y + 23f, paints.totalVal)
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
                paints.amberLabel,
            )
            y += 20f
        }

        canvas.drawText("WARRANTY & DRAINAGE DISCLAIMERS", 36f, y, paints.section)
        y += 14f
        y = drawWrappedText(canvas, "Warranty: ${quote.warrantyNotes}", 36f, y, 520f, paints.body)
        y += 8f
        drawWrappedText(canvas, "Drainage: ${quote.drainageDisclaimer}", 36f, y, 520f, paints.body)

        val sigY = PAGE_HEIGHT - 72f
        canvas.drawLine(36f, sigY, 260f, sigY, paints.rule)
        canvas.drawLine(320f, sigY, PAGE_WIDTH - 36f, sigY, paints.rule)
        canvas.drawText("Client Acceptance Signature", 36f, sigY + 14f, paints.body)
        canvas.drawText("Date", 320f, sigY + 14f, paints.body)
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

    private class PdfPaints {
        val headerBg = Paint().apply { color = Color.rgb(22, 23, 25) }
        val amberBar = Paint().apply { color = Color.rgb(229, 152, 25) }
        val cardBg = Paint().apply { color = Color.rgb(242, 243, 244) }
        val rule = Paint().apply {
            color = Color.rgb(200, 205, 212)
            strokeWidth = 1f
        }
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 224, 230)
            textSize = 9.5f
        }
        val section = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 23, 25)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 50, 58)
            textSize = 9.5f
        }
        val monoBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 23, 25)
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val amberLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(143, 87, 0)
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val totalLabel = Paint(title).apply { textSize = 12f }
        val totalVal = Paint(title).apply {
            color = Color.rgb(245, 172, 47)
            textSize = 14f
        }
    }

    private fun buildFallbackPdfBytes(
        quote: PavingQuote,
        estimate: PavingEstimateResult,
        companyName: String,
        companyPhone: String,
        companyLicense: String,
    ): ByteArray {
        val lines = listOf(
            companyName.ifBlank { "TonPave Paving Proposal" },
            "$companyPhone | $companyLicense",
            "Bid: ${quote.title}",
            String.format(Locale.US, "Paved Area: %.0f sq ft", estimate.totalAreaSqFt),
            String.format(Locale.US, "HMA Order: %.2f tons", estimate.totalHmaTons),
            String.format(Locale.US, "Base Loose: %.2f tons", estimate.subBaseLooseTons),
            String.format(Locale.US, "Total Proposal: $%,.2f", estimate.clientTotal),
        )
        val streamBody = buildString {
            append("BT /F1 12 Tf 40 780 Td ")
            lines.forEachIndexed { idx, raw ->
                val safe = raw.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                if (idx > 0) append("0 -18 Td ")
                append("($safe) Tj ")
            }
            append("ET")
        }
        val pdf = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
            append(
                "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] " +
                    "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n",
            )
            append("4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
            append("5 0 obj << /Length ${streamBody.length} >> stream\n$streamBody\nendstream endobj\n")
            append("trailer << /Root 1 0 R >>\n%%EOF\n")
        }
        return pdf.toByteArray(Charsets.US_ASCII)
    }

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
    }
}
