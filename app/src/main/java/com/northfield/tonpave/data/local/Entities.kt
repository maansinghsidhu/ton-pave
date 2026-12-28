package com.northfield.tonpave.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "paving_quotes")
data class PavingQuoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val clientName: String,
    val clientAddress: String,
    val updatedAtEpochMs: Long,
    val unitSystem: String,
    val layerSpecJson: String,
    val pricingSpecJson: String,
    val warrantyNotes: String,
    val drainageDisclaimer: String,
    val isSynced: Boolean = false,
)

@Entity(
    tableName = "quote_segments",
    foreignKeys = [
        ForeignKey(
            entity = PavingQuoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["quoteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("quoteId")],
)
data class QuoteSegmentEntity(
    @PrimaryKey val id: String,
    val quoteId: String,
    val sortOrder: Int,
    val label: String,
    val shape: String,
    val lengthFt: Double,
    val widthFt: Double,
    val flareWidthFt: Double,
    val turnaroundRadiusFt: Double,
    val includeSawCutJoint: Boolean,
)

@Entity(tableName = "quarry_mix_presets")
data class QuarryMixPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val materialType: String,
    val densityLbPerCuFt: Double,
    val swellPct: Double,
    val ratePerTon: Double,
    val isCustom: Boolean,
)
