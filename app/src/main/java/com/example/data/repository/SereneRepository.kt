package com.example.data.repository

import com.example.data.local.AppointmentEntity
import com.example.data.local.BreathingSessionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.GratitudeEntryEntity
import com.example.data.local.ReflectionQuoteEntity
import com.example.data.local.SereneDao
import com.example.data.local.SocialCheckInEntity
import kotlinx.coroutines.flow.Flow

class SereneRepository(
    private val dao: SereneDao,
) {
    val gratitudeEntries: Flow<List<GratitudeEntryEntity>> = dao.observeGratitudeEntries()
    val breathingSessions: Flow<List<BreathingSessionEntity>> = dao.observeBreathingSessions()
    val allSocialCheckIns: Flow<List<SocialCheckInEntity>> = dao.observeAllSocialCheckIns()
    val activeAppointments: Flow<List<AppointmentEntity>> = dao.observeActiveAppointments()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()
    val reflectionQuotes: Flow<List<ReflectionQuoteEntity>> = dao.observeQuotes()

    fun observeSocialCheckInsForMonth(yearMonth: String): Flow<List<SocialCheckInEntity>> =
        dao.observeSocialCheckInsForMonth(yearMonth)

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (dao.countGratitudeEntries() == 0) {
            dao.insertGratitudeAll(
                listOf(
                    GratitudeEntryEntity(
                        dateKey = "2026-06-21",
                        displayDate = "Jun 21",
                        fullDateLabel = "Tuesday, Jun 21, 2026",
                        mainGratitude = "the sunshine",
                        smallAppreciation = "Morning Coffee",
                        thankfulFor = "My Best Friend",
                        createdAtMillis = now - 1_000L,
                    ),
                    GratitudeEntryEntity(
                        dateKey = "2026-06-20",
                        displayDate = "Jun 20",
                        fullDateLabel = "Monday, Jun 20, 2026",
                        mainGratitude = "the golden sunset",
                        smallAppreciation = "Quiet evening walk",
                        thankfulFor = "Calm breath",
                        createdAtMillis = now - 86_400_000L,
                    ),
                    GratitudeEntryEntity(
                        dateKey = "2026-06-19",
                        displayDate = "Jun 19",
                        fullDateLabel = "Sunday, Jun 19, 2026",
                        mainGratitude = "my family",
                        smallAppreciation = "Warm homemade soup",
                        thankfulFor = "Shared laughter",
                        createdAtMillis = now - 2 * 86_400_000L,
                    ),
                    GratitudeEntryEntity(
                        dateKey = "2026-06-18",
                        displayDate = "Jun 18",
                        fullDateLabel = "Saturday, Jun 18, 2026",
                        mainGratitude = "the gentle breeze",
                        smallAppreciation = "Unrushed morning pages",
                        thankfulFor = "Clear quiet mind",
                        createdAtMillis = now - 3 * 86_400_000L,
                    ),
                ),
            )
        }

        if (dao.countBreathingSessions() == 0) {
            dao.insertBreathingSessionsAll(
                listOf(
                    BreathingSessionEntity(
                        dateLabel = "Tuesday, Jun 21, 2026",
                        timeLabel = "08:15 AM",
                        durationMinutes = 15,
                        soundscapeName = "Chirping Birds",
                        promptText = "Butterflies flapping their wings in an abandoned cave",
                        inhaleSec = 4,
                        holdSec = 4,
                        exhaleSec = 6,
                        earlyEnd = false,
                        pauseEvents = 0,
                        disruptionCount = 0,
                        mindfulScoreDelta = 8,
                        stressDelta = -1,
                        stressTrendLabel = "-15% vs last month",
                        createdAtMillis = now - 3_600_000L,
                    ),
                    BreathingSessionEntity(
                        dateLabel = "Monday, Jun 20, 2026",
                        timeLabel = "09:40 PM",
                        durationMinutes = 10,
                        soundscapeName = "Gentle Rain",
                        promptText = "Gentle rain tapping on a bamboo forest",
                        inhaleSec = 4,
                        holdSec = 7,
                        exhaleSec = 8,
                        earlyEnd = false,
                        pauseEvents = 1,
                        disruptionCount = 0,
                        mindfulScoreDelta = 6,
                        stressDelta = -2,
                        stressTrendLabel = "-15% vs last month",
                        createdAtMillis = now - 90_000_000L,
                    ),
                ),
            )
        }

        if (dao.countSocialCheckIns() == 0) {
            // Weighted to yield 81 pts ("Connected and supported") on December 2026
            val decEntries = listOf(
                1 to 5, 2 to 4, 3 to 5, 4 to 5, 5 to 4,
                6 to 2, 7 to 5, 8 to 5, 9 to 5, 10 to 3,
                11 to 0, 12 to 5, 13 to 4, 14 to 5, 15 to 0,
                16 to 5, 17 to 4, 18 to 5, 19 to 5, 20 to 5,
            ).map { (day, level) ->
                SocialCheckInEntity(
                    dateKey = "2026-12-${day.toString().padStart(2, '0')}",
                    yearMonth = "2026-12",
                    dayOfMonth = day,
                    connectionLevel = level,
                    note = when (level) {
                        0 -> "Needed quiet recharge time alone."
                        1, 2 -> "Brief check-in with a close friend."
                        3 -> "Warm conversation over coffee."
                        else -> "Deeply connected with loved ones."
                    },
                )
            }
            val novEntries = listOf(
                2 to 4, 4 to 4, 6 to 3, 9 to 5, 12 to 4,
                14 to 0, 17 to 5, 20 to 4, 24 to 5, 28 to 4, 29 to 3, 30 to 4,
            ).map { (day, level) ->
                SocialCheckInEntity(
                    dateKey = "2026-11-${day.toString().padStart(2, '0')}",
                    yearMonth = "2026-11",
                    dayOfMonth = day,
                    connectionLevel = level,
                    note = if (level == 0) "Low social energy day." else "Meaningful connection logged.",
                )
            }
            dao.upsertSocialCheckInsAll(decEntries + novEntries)
        }

        if (dao.countAppointments() == 0) {
            dao.insertAppointmentsAll(
                listOf(
                    AppointmentEntity(
                        dayKey = "2026-06-21",
                        hourLabel = "7 AM",
                        hourOrder = 7,
                        doctorName = "Dr. Jamie F. Jones",
                        specialty = "CBT Therapist",
                        rating = 4.8f,
                        topic = "Mindful Stress Reset 101",
                        avatarColorIndex = 0,
                    ),
                    AppointmentEntity(
                        dayKey = "2026-06-21",
                        hourLabel = "9 AM",
                        hourOrder = 9,
                        doctorName = "Dr. Saylor Vance",
                        specialty = "Neurologist",
                        rating = 4.8f,
                        topic = "Restorative Sleep & Focus",
                        avatarColorIndex = 1,
                    ),
                    AppointmentEntity(
                        dayKey = "2026-06-21",
                        hourLabel = "12 PM",
                        hourOrder = 12,
                        doctorName = "Dr. Hannah Lector",
                        specialty = "Certified Psychiatrist",
                        rating = 4.9f,
                        topic = "Emotional Grounding Check-in",
                        avatarColorIndex = 2,
                    ),
                    AppointmentEntity(
                        dayKey = "2026-06-21",
                        hourLabel = "1 PM",
                        hourOrder = 13,
                        doctorName = "Dr. Julian Park",
                        specialty = "Mindfulness Coach",
                        rating = 4.8f,
                        topic = "Breathwork & Anxiety Relief",
                        avatarColorIndex = 3,
                    ),
                    AppointmentEntity(
                        dayKey = "2026-06-23",
                        hourLabel = "10 AM",
                        hourOrder = 10,
                        doctorName = "Dr. Hannah Lector",
                        specialty = "Certified Psychiatrist",
                        rating = 4.9f,
                        topic = "Weekly Wellbeing Review",
                        avatarColorIndex = 2,
                    ),
                ),
            )
        }

        if (dao.countChatMessages() == 0) {
            dao.insertChatMessagesAll(
                listOf(
                    ChatMessageEntity(
                        isUser = true,
                        senderName = "Shinomiya",
                        text = "Hi, I've felt drained lately and it's been hard to stay grounded during busy mornings.",
                        timeLabel = "11:24",
                        createdAtMillis = now - 600_000L,
                    ),
                    ChatMessageEntity(
                        isUser = false,
                        senderName = "Dr. Hannah Lector",
                        text = "It sounds like you've been carrying a lot of quiet fatigue lately. That can feel heavy. What part of your morning feels most overwhelming right now?",
                        timeLabel = "11:25",
                        createdAtMillis = now - 540_000L,
                    ),
                    ChatMessageEntity(
                        isUser = true,
                        senderName = "Shinomiya",
                        text = "Mostly waking up and immediately rushing into messages before I even take a breath.",
                        timeLabel = "11:26",
                        createdAtMillis = now - 480_000L,
                    ),
                    ChatMessageEntity(
                        isUser = false,
                        senderName = "Dr. Hannah Lector",
                        text = "That makes complete sense. Even two slow minutes of exhale-focused breathing before opening notifications can soften your nervous system. Would you like a gentle 3-step morning anchor?",
                        timeLabel = "11:27",
                        createdAtMillis = now - 420_000L,
                    ),
                ),
            )
        }

        if (dao.countQuotes() == 0) {
            dao.insertQuotesAll(
                listOf(
                    ReflectionQuoteEntity(
                        quoteNumber = 99,
                        quoteText = "Stillness is not the absence of motion, but the quiet courage to meet each passing hour without losing your center.",
                        author = "SereneSpace Daily Reflection",
                        loveCount = 125,
                        likeCount = 99,
                        shareCount = 7,
                        isLoved = false,
                        isLiked = false,
                        isSaved = true,
                    ),
                    ReflectionQuoteEntity(
                        quoteNumber = 98,
                        quoteText = "You cannot command the weather of the day, yet you can always choose the warmth you carry inside your own breath.",
                        author = "Evening Stoic Journal",
                        loveCount = 84,
                        likeCount = 62,
                        shareCount = 5,
                        isLoved = true,
                        isLiked = false,
                        isSaved = false,
                    ),
                    ReflectionQuoteEntity(
                        quoteNumber = 97,
                        quoteText = "Small gratitude practiced gently turns an ordinary Tuesday into a sanctuary.",
                        author = "Botanical Mindfulness Notes",
                        loveCount = 142,
                        likeCount = 110,
                        shareCount = 11,
                        isLoved = false,
                        isLiked = true,
                        isSaved = false,
                    ),
                ),
            )
        }
    }

    suspend fun addGratitude(entry: GratitudeEntryEntity) = dao.insertGratitude(entry)

    suspend fun deleteGratitude(id: Long) = dao.deleteGratitude(id)

    suspend fun saveBreathingSession(session: BreathingSessionEntity): Long =
        dao.insertBreathingSession(session)

    suspend fun upsertSocialCheckIn(checkIn: SocialCheckInEntity) =
        dao.upsertSocialCheckIn(checkIn)

    suspend fun bookAppointment(appointment: AppointmentEntity) =
        dao.insertAppointment(appointment)

    suspend fun rescheduleAppointment(appointment: AppointmentEntity) =
        dao.updateAppointment(appointment)

    suspend fun cancelAppointment(id: Long) = dao.cancelAppointment(id)

    suspend fun restoreAppointment(id: Long) = dao.restoreAppointment(id)

    suspend fun addChatMessage(message: ChatMessageEntity) = dao.insertChatMessage(message)

    suspend fun addReflectionQuote(quote: ReflectionQuoteEntity): Long = dao.insertQuote(quote)

    suspend fun updateQuote(quote: ReflectionQuoteEntity) = dao.updateQuote(quote)
}
