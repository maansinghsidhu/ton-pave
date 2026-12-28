package com.northfield.tonpave.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class QuoteWithSegments(
    @Embedded val quote: PavingQuoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "quoteId",
    )
    val segments: List<QuoteSegmentEntity>,
)

@Dao
interface PavingQuoteDao {
    @Transaction
    @Query("SELECT * FROM paving_quotes ORDER BY updatedAtEpochMs DESC")
    fun observeAllQuotes(): Flow<List<QuoteWithSegments>>

    @Transaction
    @Query("SELECT * FROM paving_quotes WHERE id = :quoteId")
    suspend fun getQuoteById(quoteId: String): QuoteWithSegments?

    @Upsert
    suspend fun upsertQuote(quote: PavingQuoteEntity)

    @Upsert
    suspend fun upsertSegments(segments: List<QuoteSegmentEntity>)

    @Query("DELETE FROM quote_segments WHERE quoteId = :quoteId AND id NOT IN (:retainedIds)")
    suspend fun deleteRemovedSegments(quoteId: String, retainedIds: List<String>)

    @Query("DELETE FROM quote_segments WHERE quoteId = :quoteId")
    suspend fun deleteAllSegmentsForQuote(quoteId: String)

    @Query("DELETE FROM paving_quotes WHERE id = :quoteId")
    suspend fun deleteQuote(quoteId: String)

    @Transaction
    suspend fun saveQuoteWithSegments(
        quote: PavingQuoteEntity,
        segments: List<QuoteSegmentEntity>,
    ) {
        upsertQuote(quote)
        if (segments.isEmpty()) {
            deleteAllSegmentsForQuote(quote.id)
        } else {
            deleteRemovedSegments(quote.id, segments.map { it.id })
            upsertSegments(segments)
        }
    }
}

@Dao
interface QuarryMixDao {
    @Query("SELECT * FROM quarry_mix_presets ORDER BY isCustom DESC, name ASC")
    fun observeAllMixes(): Flow<List<QuarryMixPresetEntity>>

    @Upsert
    suspend fun upsertMixes(mixes: List<QuarryMixPresetEntity>)

    @Upsert
    suspend fun upsertMix(mix: QuarryMixPresetEntity)

    @Query("DELETE FROM quarry_mix_presets WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomMix(id: String)
}
