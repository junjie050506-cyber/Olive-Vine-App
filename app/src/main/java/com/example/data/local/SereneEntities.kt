package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gratitude_entries")
data class GratitudeEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,          // e.g., "2026-12-14"
    val displayDate: String,      // e.g., "Dec 14"
    val fullDateLabel: String,    // e.g., "Monday, Dec 14, 2026"
    val mainGratitude: String,    // e.g., "the sunshine"
    val smallAppreciation: String,// e.g., "Morning Coffee"
    val thankfulFor: String,      // e.g., "My Best Friend"
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "breathing_sessions")
data class BreathingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateLabel: String,        // e.g., "Monday, Dec 14, 2026"
    val timeLabel: String,        // e.g., "08:30 AM"
    val durationMinutes: Int,     // e.g., 10
    val soundscapeName: String,   // e.g., "Chirping Birds"
    val promptText: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val earlyEnd: Boolean,
    val pauseEvents: Int,
    val disruptionCount: Int,
    val mindfulScoreDelta: Int,
    val stressDelta: Int,
    val stressTrendLabel: String, // e.g., "-15% vs last month"
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "social_checkins")
data class SocialCheckInEntity(
    @PrimaryKey val dateKey: String, // e.g., "2026-12-14"
    val yearMonth: String,           // e.g., "2026-12"
    val dayOfMonth: Int,
    val connectionLevel: Int,        // 0 = low connection (crossed), 1..5 = sage dots
    val note: String = "",
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayKey: String,           // e.g., "2026-12-14"
    val hourLabel: String,        // e.g., "7 AM", "9 AM", "12 PM", "1 PM"
    val hourOrder: Int,           // 7..13
    val doctorName: String,
    val specialty: String,
    val rating: Float,
    val topic: String,
    val avatarColorIndex: Int,
    val isCancelled: Boolean = false,
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val senderName: String,
    val text: String,
    val timeLabel: String,
    val isSampleNotice: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reflection_quotes")
data class ReflectionQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quoteNumber: Int,
    val quoteText: String,
    val author: String,
    val loveCount: Int,
    val likeCount: Int,
    val shareCount: Int,
    val isLoved: Boolean = false,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
)
