package com.northfield.tonpave.data.repository

import com.northfield.tonpave.data.local.PavingQuoteDao
import com.northfield.tonpave.data.local.PavingQuoteEntity
import com.northfield.tonpave.data.local.QuarryMixDao
import com.northfield.tonpave.data.local.QuarryMixPresetEntity
import com.northfield.tonpave.data.local.QuoteSegmentEntity
import com.northfield.tonpave.data.local.QuoteWithSegments
import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.PavementLayerSpec
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.PricingAndHaulSpec
import com.northfield.tonpave.domain.QuarryMixPreset
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class QuoteRepository(
    private val quoteDao: PavingQuoteDao,
    private val mixDao: QuarryMixDao,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun observeQuotes(): Flow<List<PavingQuote>> =
        quoteDao.observeAllQuotes().map { list ->
            list.map(::toDomain)
        }

    fun observeQuarryMixes(): Flow<List<QuarryMixPreset>> =
        mixDao.observeAllMixes().map { entities ->
            entities.map { entity ->
                QuarryMixPreset(
                    id = entity.id,
                    name = entity.name,
                    materialType = entity.materialType,
                    densityLbPerCuFt = entity.densityLbPerCuFt,
                    swellPct = entity.swellPct,
                    ratePerTon = entity.ratePerTon,
                    isCustom = entity.isCustom,
                )
            }
        }

    suspend fun ensureDefaultMixesSeeded() {
        val defaults = PavingCalculator.defaultQuarryMixPresets().map { preset ->
            QuarryMixPresetEntity(
                id = preset.id,
                name = preset.name,
                materialType = preset.materialType,
                densityLbPerCuFt = preset.densityLbPerCuFt,
                swellPct = preset.swellPct,
                ratePerTon = preset.ratePerTon,
                isCustom = false,
            )
        }
        mixDao.upsertMixes(defaults)
    }

    suspend fun saveQuote(quote: PavingQuote) {
        val entity = PavingQuoteEntity(
            id = quote.id,
            title = quote.title,
            clientName = quote.clientName,
            clientAddress = quote.clientAddress,
            updatedAtEpochMs = quote.updatedAtEpochMs,
            unitSystem = quote.unitSystem.name,
            layerSpecJson = json.encodeToString(quote.layerSpec),
            pricingSpecJson = json.encodeToString(quote.pricingSpec),
            warrantyNotes = quote.warrantyNotes,
            drainageDisclaimer = quote.drainageDisclaimer,
            isSynced = quote.isSynced,
        )
        val segmentEntities = quote.segments.mapIndexed { index, seg ->
            QuoteSegmentEntity(
                id = seg.id,
                quoteId = quote.id,
                sortOrder = index,
                label = seg.label,
                shape = seg.shape.name,
                lengthFt = seg.lengthFt,
                widthFt = seg.widthFt,
                flareWidthFt = seg.flareWidthFt,
                turnaroundRadiusFt = seg.turnaroundRadiusFt,
                includeSawCutJoint = seg.includeSawCutJoint,
            )
        }
        quoteDao.saveQuoteWithSegments(entity, segmentEntities)
    }

    suspend fun deleteQuote(quoteId: String) {
        quoteDao.deleteQuote(quoteId)
    }

    suspend fun saveCustomMix(preset: QuarryMixPreset) {
        mixDao.upsertMix(
            QuarryMixPresetEntity(
                id = preset.id,
                name = preset.name,
                materialType = preset.materialType,
                densityLbPerCuFt = preset.densityLbPerCuFt,
                swellPct = preset.swellPct,
                ratePerTon = preset.ratePerTon,
                isCustom = true,
            ),
        )
    }

    suspend fun deleteCustomMix(mixId: String) {
        mixDao.deleteCustomMix(mixId)
    }

    private fun toDomain(item: QuoteWithSegments): PavingQuote {
        val q = item.quote
        val layerSpec = runCatching {
            json.decodeFromString<PavementLayerSpec>(q.layerSpecJson)
        }.getOrDefault(PavementLayerSpec())
        val pricingSpec = runCatching {
            json.decodeFromString<PricingAndHaulSpec>(q.pricingSpecJson)
        }.getOrDefault(PricingAndHaulSpec())
        val unit = runCatching { UnitSystem.valueOf(q.unitSystem) }.getOrDefault(UnitSystem.IMPERIAL)

        val segments = item.segments.sortedBy { it.sortOrder }.map { seg ->
            DrivewaySegment(
                id = seg.id,
                label = seg.label,
                shape = runCatching { SegmentShape.valueOf(seg.shape) }
                    .getOrDefault(SegmentShape.RECTANGLE),
                lengthFt = seg.lengthFt,
                widthFt = seg.widthFt,
                flareWidthFt = seg.flareWidthFt,
                turnaroundRadiusFt = seg.turnaroundRadiusFt,
                includeSawCutJoint = seg.includeSawCutJoint,
            )
        }

        return PavingQuote(
            id = q.id,
            title = q.title,
            clientName = q.clientName,
            clientAddress = q.clientAddress,
            updatedAtEpochMs = q.updatedAtEpochMs,
            unitSystem = unit,
            segments = segments,
            layerSpec = layerSpec,
            pricingSpec = pricingSpec,
            warrantyNotes = q.warrantyNotes,
            drainageDisclaimer = q.drainageDisclaimer,
            isSynced = q.isSynced,
        )
    }
}
