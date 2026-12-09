package pe.uncp.senas.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.uncp.senas.data.Alphabet
import pe.uncp.senas.data.local.LetterMasteryEntity
import pe.uncp.senas.notifications.ReminderScheduler
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class DomainLogicTest {

    @Test
    fun curriculumCoversAllTwentyFourStaticLettersWithoutDuplicates() {
        val expected = Alphabet.letters.filter { it.recognized }.map { it.letter }.toSet()
        val lessonLetters = PracticeCurriculum.lessons.flatMap { it.letters }

        assertEquals(24, expected.size)
        assertEquals(24, lessonLetters.size)
        assertEquals(expected, lessonLetters.toSet())
        assertFalse(lessonLetters.contains("J"))
        assertFalse(lessonLetters.contains("Ñ"))
        assertFalse(lessonLetters.contains("Z"))
    }

    @Test
    fun streakCalculatorHandlesActiveTodayYesterdayAndGaps() {
        val today = LocalDate.of(2026, 12, 2).toEpochDay()

        val empty = StreakCalculator.compute(emptyMap(), today)
        assertEquals(0, empty.currentStreak)
        assertEquals(0, empty.longestStreak)
        assertFalse(empty.practicedToday)
        assertEquals(7, empty.last7Days.size)

        // Practiced today, yesterday, and 2 days ago (3-day streak) plus an older 4-day streak
        val map = mapOf(
            today to 2,
            today - 1 to 1,
            today - 2 to 3,
            today - 6 to 1,
            today - 7 to 1,
            today - 8 to 1,
            today - 9 to 1,
        )
        val result = StreakCalculator.compute(map, today)
        assertEquals(3, result.currentStreak)
        assertEquals(4, result.longestStreak)
        assertTrue(result.practicedToday)
        assertEquals(7, result.totalActiveDays)
        assertTrue(result.last7Days.last().isToday)
        assertEquals(2, result.last7Days.last().actions)

        // Practiced yesterday and 2 days ago, not yet today -> streak still alive at 2
        val yesterdayOnly = mapOf(today - 1 to 1, today - 2 to 1)
        val yResult = StreakCalculator.compute(yesterdayOnly, today)
        assertEquals(2, yResult.currentStreak)
        assertFalse(yResult.practicedToday)

        // Broken streak (last practiced 2 days ago) -> current streak 0, longest 1
        val broken = StreakCalculator.compute(mapOf(today - 2 to 1), today)
        assertEquals(0, broken.currentStreak)
        assertEquals(1, broken.longestStreak)
    }

    @Test
    fun masteryCalculatorAppliesThresholdAndAverages() {
        assertEquals(MasteryStatus.NOT_STARTED, MasteryCalculator.statusFor(0, 0))
        assertEquals(MasteryStatus.IN_PROGRESS, MasteryCalculator.statusFor(2, 2))
        assertEquals(MasteryStatus.IN_PROGRESS, MasteryCalculator.statusFor(3, 5)) // 60% < 75%
        assertEquals(MasteryStatus.MASTERED, MasteryCalculator.statusFor(3, 4)) // 75% and 3 corrects
        assertEquals(MasteryStatus.MASTERED, MasteryCalculator.statusFor(4, 4))

        val records = listOf(
            LetterMasteryEntity(userId = 1L, letter = "A", attempts = 4, corrects = 4),
            LetterMasteryEntity(userId = 1L, letter = "B", attempts = 4, corrects = 2),
        )
        assertEquals(0.75f, MasteryCalculator.averageAccuracy(records), 0.001f)
        val grid = MasteryCalculator.buildLetterGrid(records)
        assertEquals(24, grid.size)
        assertEquals(MasteryStatus.MASTERED, grid.first { it.letter == "A" }.status)
        assertEquals(MasteryStatus.IN_PROGRESS, grid.first { it.letter == "B" }.status)
        assertEquals(MasteryStatus.NOT_STARTED, grid.first { it.letter == "C" }.status)
    }

    @Test
    fun levelProgressionScalesWithXp() {
        val lv1 = PracticeCurriculum.levelForXp(0)
        assertEquals(1, lv1.level)
        assertEquals("Principiante", lv1.title)

        val lv2 = PracticeCurriculum.levelForXp(200)
        assertEquals(2, lv2.level)
        assertTrue(lv2.progress > 0f && lv2.progress < 1f)

        val maxLv = PracticeCurriculum.levelForXp(3000)
        assertEquals(6, maxLv.level)
        assertEquals("Maestro LSP", maxLv.title)
    }

    @Test
    fun reminderSchedulerComputesPositiveDelayTodayOrTomorrow() {
        val zone = ZoneId.of("America/Lima")
        val now = ZonedDateTime.of(2026, 12, 2, 10, 0, 0, 0, zone)

        // Same day at 12:30 -> 2h 30m
        val sameDayMs = ReminderScheduler.calculateInitialDelayMillis(12, 30, now)
        assertEquals((2 * 60 + 30) * 60 * 1000L, sameDayMs)

        // Past time 09:00 -> next day 09:00 -> 23h
        val nextDayMs = ReminderScheduler.calculateInitialDelayMillis(9, 0, now)
        assertEquals(23 * 60 * 60 * 1000L, nextDayMs)
    }
}
