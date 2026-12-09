package pe.uncp.senas.domain

import java.time.DayOfWeek
import java.time.LocalDate

data class DayActivityPoint(
    val epochDay: Long,
    val label: String,
    val actions: Int,
    val isToday: Boolean,
)

data class StreakSummary(
    val currentStreak: Int,
    val longestStreak: Int,
    val practicedToday: Boolean,
    val totalActiveDays: Int,
    val last7Days: List<DayActivityPoint>,
)

object StreakCalculator {
    fun compute(
        actionsByEpochDay: Map<Long, Int>,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): StreakSummary {
        val activeDays = actionsByEpochDay
            .filterValues { it > 0 }
            .keys
            .sorted()

        val practicedToday = (actionsByEpochDay[todayEpochDay] ?: 0) > 0

        // Current streak counts consecutive days ending today, or ending yesterday if today hasn't started yet.
        var currentStreak = 0
        val anchor = when {
            practicedToday -> todayEpochDay
            (actionsByEpochDay[todayEpochDay - 1] ?: 0) > 0 -> todayEpochDay - 1
            else -> null
        }
        if (anchor != null) {
            var cursor = anchor
            while ((actionsByEpochDay[cursor] ?: 0) > 0) {
                currentStreak++
                cursor--
            }
        }

        // Longest streak across all history.
        var longestStreak = 0
        var run = 0
        var prev: Long? = null
        for (day in activeDays) {
            run = if (prev != null && day == prev + 1L) run + 1 else 1
            if (run > longestStreak) longestStreak = run
            prev = day
        }

        // Last 7 days ending today.
        val last7Days = (6 downTo 0).map { offset ->
            val day = todayEpochDay - offset
            val date = LocalDate.ofEpochDay(day)
            DayActivityPoint(
                epochDay = day,
                label = shortSpanishDay(date.dayOfWeek),
                actions = actionsByEpochDay[day] ?: 0,
                isToday = offset == 0,
            )
        }

        return StreakSummary(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            practicedToday = practicedToday,
            totalActiveDays = activeDays.size,
            last7Days = last7Days,
        )
    }

    private fun shortSpanishDay(dow: DayOfWeek): String = when (dow) {
        DayOfWeek.MONDAY -> "L"
        DayOfWeek.TUESDAY -> "M"
        DayOfWeek.WEDNESDAY -> "X"
        DayOfWeek.THURSDAY -> "J"
        DayOfWeek.FRIDAY -> "V"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "D"
    }
}
