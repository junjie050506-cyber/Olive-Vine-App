package com.example

import com.example.audio.AmbientPreset
import com.example.audio.AmbientSoundLayer
import com.example.audio.toDefaultLayerMix
import com.example.data.ai.BreathingGoal
import com.example.data.ai.SampleWellnessAiRepository
import com.example.ui.utils.SereneDateProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductionReadinessUnitTest {

    @Test
    fun `date provider builds live 7-day week strip containing today`() {
        val week = SereneDateProvider.currentWeekDays()
        assertEquals(7, week.size)
        assertTrue(week.any { it.dateKey == SereneDateProvider.todayDateKey() })
    }

    @Test
    fun `date provider trailing 7 days ends on today`() {
        val trailing = SereneDateProvider.trailing7Days()
        assertEquals(7, trailing.size)
        assertTrue(trailing.last().isToday)
        assertEquals(SereneDateProvider.todayDateKey(), trailing.last().dateKey)
    }

    @Test
    fun `date provider parses any full date label into canonical yyyy-MM-dd`() {
        val todayLabel = SereneDateProvider.todayFullDateLabel()
        assertEquals(SereneDateProvider.todayDateKey(), SereneDateProvider.parseDateLabelToKey(todayLabel))
        assertEquals("2026-12-17", SereneDateProvider.parseDateLabelToKey("Thursday, Dec 17, 2026"))
    }

    @Test
    fun `surrounding months includes current month with valid weekday offset`() {
        val months = SereneDateProvider.surroundingMonths()
        assertEquals(3, months.size)
        val current = months.firstOrNull { it.yearMonth == SereneDateProvider.todayYearMonth() }
        assertNotNull(current)
        assertTrue(current!!.startWeekdayOffset in 0..6)
        assertTrue(current.daysInMonth in 28..31)
    }

    @Test
    fun `wellness guidance responses have no prototype sample prefixes`() = runTest {
        val repo = SampleWellnessAiRepository()
        val chatReply = repo.sendWellnessChatMessage("I feel anxious about work", "Lalitha Manoharan")
        assertFalse(chatReply.message.contains("[Sample Response]"))
        assertFalse(chatReply.isSampleResponse)

        val plan = repo.generateSoundscapePlan("Calm forest rain", AmbientPreset.GENTLE_RAIN, BreathingGoal.CALM_ANXIETY)
        assertFalse(plan.aiGuidanceSummary.startsWith("AI "))
        assertFalse(plan.isSampleResponse)
        assertEquals(AmbientPreset.GENTLE_RAIN, plan.recommendedPreset)

        val quote = repo.generateReflectionQuote(0)
        assertFalse(quote.author.contains("Sample"))
        assertFalse(quote.isSampleResponse)
    }

    @Test
    fun `every ambient preset maps to normalized active layers`() {
        AmbientPreset.entries.forEach { preset ->
            val mix = preset.toDefaultLayerMix()
            assertTrue(mix.isNotEmpty())
            mix.values.forEach { vol ->
                assertTrue(vol in 0f..1f)
            }
            assertTrue(mix.keys.all { it in AmbientSoundLayer.entries })
        }
    }
}
