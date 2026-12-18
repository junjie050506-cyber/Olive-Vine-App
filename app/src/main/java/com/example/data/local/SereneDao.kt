package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SereneDao {
    // Gratitude
    @Query("SELECT * FROM gratitude_entries ORDER BY createdAtMillis DESC")
    fun observeGratitudeEntries(): Flow<List<GratitudeEntryEntity>>

    @Query("SELECT COUNT(*) FROM gratitude_entries")
    suspend fun countGratitudeEntries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitude(entry: GratitudeEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitudeAll(entries: List<GratitudeEntryEntity>)

    @Query("DELETE FROM gratitude_entries WHERE id = :id")
    suspend fun deleteGratitude(id: Long)

    // Breathing Sessions
    @Query("SELECT * FROM breathing_sessions ORDER BY createdAtMillis DESC")
    fun observeBreathingSessions(): Flow<List<BreathingSessionEntity>>

    @Query("SELECT COUNT(*) FROM breathing_sessions")
    suspend fun countBreathingSessions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreathingSession(session: BreathingSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreathingSessionsAll(sessions: List<BreathingSessionEntity>)

    // Social Check-Ins
    @Query("SELECT * FROM social_checkins WHERE yearMonth = :yearMonth ORDER BY dayOfMonth ASC")
    fun observeSocialCheckInsForMonth(yearMonth: String): Flow<List<SocialCheckInEntity>>

    @Query("SELECT * FROM social_checkins ORDER BY dateKey ASC")
    fun observeAllSocialCheckIns(): Flow<List<SocialCheckInEntity>>

    @Query("SELECT COUNT(*) FROM social_checkins")
    suspend fun countSocialCheckIns(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialCheckIn(checkIn: SocialCheckInEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialCheckInsAll(checkIns: List<SocialCheckInEntity>)

    // Appointments
    @Query("SELECT * FROM appointments WHERE isCancelled = 0 ORDER BY dayKey ASC, hourOrder ASC")
    fun observeActiveAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT COUNT(*) FROM appointments")
    suspend fun countAppointments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointmentsAll(appointments: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    @Query("UPDATE appointments SET isCancelled = 1 WHERE id = :id")
    suspend fun cancelAppointment(id: Long)

    @Query("UPDATE appointments SET isCancelled = 0 WHERE id = :id")
    suspend fun restoreAppointment(id: Long)

    @Query(
        "UPDATE appointments SET doctorName = :name, specialty = :specialty, rating = :rating, avatarColorIndex = :avatarColorIndex WHERE doctorName != :name",
    )
    suspend fun normalizeTherapistInAppointments(
        name: String,
        specialty: String,
        rating: Float,
        avatarColorIndex: Int,
    )

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY createdAtMillis ASC, id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun countChatMessages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessagesAll(messages: List<ChatMessageEntity>)

    @Query("UPDATE chat_messages SET senderName = :name WHERE isUser = 0 AND senderName != 'Mindful AI' AND senderName != :name")
    suspend fun normalizeTherapistInChat(name: String)

    // Reflection Quotes
    @Query("SELECT * FROM reflection_quotes ORDER BY id DESC")
    fun observeQuotes(): Flow<List<ReflectionQuoteEntity>>

    @Query("SELECT COUNT(*) FROM reflection_quotes")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: ReflectionQuoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotesAll(quotes: List<ReflectionQuoteEntity>)

    @Update
    suspend fun updateQuote(quote: ReflectionQuoteEntity)
}
