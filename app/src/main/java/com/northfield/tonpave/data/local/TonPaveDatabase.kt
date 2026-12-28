package com.northfield.tonpave.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PavingQuoteEntity::class,
        QuoteSegmentEntity::class,
        QuarryMixPresetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TonPaveDatabase : RoomDatabase() {
    abstract fun pavingQuoteDao(): PavingQuoteDao
    abstract fun quarryMixDao(): QuarryMixDao

    companion object {
        @Volatile
        private var instance: TonPaveDatabase? = null

        fun getInstance(context: Context): TonPaveDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TonPaveDatabase::class.java,
                    "tonpave.db",
                ).build().also { instance = it }
            }
    }
}
