package com.northfield.tonpave.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.SegmentShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class ExtractedSegmentDto(
    val label: String = "Main Driveway",
    val shape: String = "RECTANGLE",
    val lengthFt: Double = 45.0,
    val widthFt: Double = 18.0,
    val flareWidthFt: Double = 24.0,
    val turnaroundRadiusFt: Double = 14.0,
)

@Serializable
data class ScaleTicketParseResult(
    val mixName: String = "9.5mm Dense Surface HMA",
    val hmaDensityLbPerCuFt: Double = 145.0,
    val hmaRatePerTon: Double = 116.50,
    val gravelDensityLbPerCuFt: Double = 128.0,
    val gravelRatePerTon: Double = 33.0,
    val segments: List<ExtractedSegmentDto> = emptyList(),
    val notes: String = "",
    val isPreviewFallback: Boolean = false,
) {
    fun toDomainSegments(): List<DrivewaySegment> =
        segments.take(20).mapIndexed { idx, dto ->
            val shape = runCatching { SegmentShape.valueOf(dto.shape.uppercase()) }
                .getOrDefault(SegmentShape.RECTANGLE)
            DrivewaySegment(
                id = "ai_${UUID.randomUUID().toString().take(8)}_$idx",
                label = dto.label.ifBlank { "Segment ${idx + 1}" },
                shape = shape,
                lengthFt = dto.lengthFt.coerceIn(1.0, 2000.0),
                widthFt = dto.widthFt.coerceIn(1.0, 500.0),
                flareWidthFt = dto.flareWidthFt.coerceIn(0.0, 500.0),
                turnaroundRadiusFt = dto.turnaroundRadiusFt.coerceIn(0.0, 250.0),
                includeSawCutJoint = shape == SegmentShape.TRAPEZOID_APRON,
            )
        }
}

class ScaleTicketAiParser(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun parseUri(uri: Uri): Result<ScaleTicketParseResult> = withContext(Dispatchers.IO) {
        val bitmap = decodeScaledBitmap(uri)
            ?: return@withContext Result.failure(IllegalArgumentException("Unable to decode image"))
        parseBitmap(bitmap)
    }

    suspend fun parseSamplePreview(): ScaleTicketParseResult = withContext(Dispatchers.Default) {
        previewFallbackResult(
            note = "Parsed sample 9.5mm PG64-22 plant ticket + driveway sketch (offline preview).",
        )
    }

    suspend fun parseBitmap(bitmap: Bitmap): Result<ScaleTicketParseResult> = withContext(Dispatchers.IO) {
        val hasFirebase = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            return@withContext Result.success(
                previewFallbackResult("Offline/CI preview mode (Firebase config absent)."),
            )
        }

        val prompt = """
            You are an asphalt paving and quarry scale-ticket parser.
            Inspect the uploaded plant weigh ticket or hand-drawn driveway sketch and return ONLY valid JSON:
            {
              "mixName": "string",
              "hmaDensityLbPerCuFt": number (between 120 and 160),
              "hmaRatePerTon": number,
              "gravelDensityLbPerCuFt": number (between 105 and 140),
              "gravelRatePerTon": number,
              "segments": [
                {
                  "label": "string",
                  "shape": "RECTANGLE" | "TRAPEZOID_APRON" | "HAMMERHEAD_TURNAROUND",
                  "lengthFt": number,
                  "widthFt": number,
                  "flareWidthFt": number,
                  "turnaroundRadiusFt": number
                }
              ],
              "notes": "short summary"
            }
        """.trimIndent()

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(modelName = "gemini-2.5-flash")
            val response = model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
            val raw = response.text.orEmpty()
                .replace("```json", "")
                .replace("```", "")
                .trim()
            val start = raw.indexOf('{')
            val end = raw.lastIndexOf('}')
            if (start in 0 until end) {
                json.decodeFromString<ScaleTicketParseResult>(raw.substring(start, end + 1))
            } else {
                previewFallbackResult("Could not extract structured JSON; loaded baseline mix.")
            }
        }.recover {
            previewFallbackResult("Offline fallback (${it.localizedMessage ?: "network unavailable"}).")
        }
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
        var sample = 1
        while (opts.outWidth / sample > 1280 || opts.outHeight / sample > 1280) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    private fun previewFallbackResult(note: String): ScaleTicketParseResult =
        ScaleTicketParseResult(
            mixName = "Superpave 9.5mm PG64-22",
            hmaDensityLbPerCuFt = 146.5,
            hmaRatePerTon = 118.0,
            gravelDensityLbPerCuFt = 128.0,
            gravelRatePerTon = 33.5,
            segments = listOf(
                ExtractedSegmentDto(
                    label = "Main Driveway Run",
                    shape = "RECTANGLE",
                    lengthFt = 54.0,
                    widthFt = 18.0,
                ),
                ExtractedSegmentDto(
                    label = "Street Bellmouth Apron",
                    shape = "TRAPEZOID_APRON",
                    lengthFt = 12.0,
                    widthFt = 18.0,
                    flareWidthFt = 26.0,
                ),
            ),
            notes = note,
            isPreviewFallback = true,
        )
}
