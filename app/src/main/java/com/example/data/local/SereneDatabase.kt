package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GratitudeEntryEntity::class,
        BreathingSessionEntity::class,
        SocialCheckInEntity::class,
        AppointmentEntity::class,
        ChatMessageEntity::class,
        ReflectionQuoteEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class SereneDatabase : RoomDatabase() {
    abstract fun sereneDao(): SereneDao

    companion object {
        @Volatile
        private var INSTANCE: SereneDatabase? = null

        fun getInstance(context: Context): SereneDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SereneDatabase::class.java,
                    "serenespace_db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
