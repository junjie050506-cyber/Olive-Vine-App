package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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

        /**
         * Preserves existing user data when upgrading from initial schema v1 to v2.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reflection_quotes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `quoteNumber` INTEGER NOT NULL,
                        `quoteText` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `loveCount` INTEGER NOT NULL,
                        `likeCount` INTEGER NOT NULL,
                        `shareCount` INTEGER NOT NULL,
                        `isLoved` INTEGER NOT NULL,
                        `isLiked` INTEGER NOT NULL,
                        `isSaved` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun getInstance(context: Context): SereneDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SereneDatabase::class.java,
                    "serenespace_db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
