package pe.uncp.senas.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import pe.uncp.senas.data.local.ActivityDayDao
import pe.uncp.senas.data.local.ActivityDayEntity
import pe.uncp.senas.data.local.LetterMasteryEntity
import pe.uncp.senas.data.local.PracticeDao
import pe.uncp.senas.data.local.PracticeSessionEntity
import pe.uncp.senas.data.local.UserDao
import pe.uncp.senas.domain.MasteryCalculator
import pe.uncp.senas.domain.MasteryStatus
import pe.uncp.senas.domain.PracticeCurriculum
import pe.uncp.senas.domain.ProgressSummary
import pe.uncp.senas.domain.StreakCalculator
import java.time.LocalDate

class PracticeRepository(
    private val practiceDao: PracticeDao,
    private val activityDayDao: ActivityDayDao,
    private val userDao: UserDao,
) {
    fun observeRecentSessions(userId: Long, limit: Int = 15): Flow<List<PracticeSessionEntity>> =
        practiceDao.observeRecentSessions(userId, limit)

    fun observeProgressSummary(userId: Long): Flow<ProgressSummary> = combine(
        practiceDao.observeLetterMastery(userId),
        practiceDao.observeAllSessions(userId),
        activityDayDao.observeActivityDays(userId),
    ) { masteryList, sessions, days ->
        val grid = MasteryCalculator.buildLetterGrid(masteryList)
        val mastered = grid.count { it.status == MasteryStatus.MASTERED }
        val inProgress = grid.count { it.status == MasteryStatus.IN_PROGRESS }
        val notStarted = grid.count { it.status == MasteryStatus.NOT_STARTED }
        val avgAccuracy = MasteryCalculator.averageAccuracy(masteryList)
        val bestTimed = sessions
            .filter { it.mode == "TIMED_CHALLENGE" }
            .maxOfOrNull { it.score } ?: 0
        val dayMap = days.associate { it.epochDay to it.actionsCount }
        val streak = StreakCalculator.compute(dayMap)

        ProgressSummary(
            masteredCount = mastered,
            inProgressCount = inProgress,
            notStartedCount = notStarted,
            totalRecognizable = PracticeCurriculum.recognizedLetters.size,
            averageAccuracy = avgAccuracy,
            totalSessions = sessions.size,
            bestTimedScore = bestTimed,
            letterGrid = grid,
            streak = streak,
        )
    }

    fun observeBestLessonScores(userId: Long): Flow<Map<String, Int>> =
        practiceDao.observeAllSessions(userId).combine(practiceDao.observeLetterMastery(userId)) { sessions, _ ->
            sessions
                .filter { it.mode == "LESSON" && it.lessonId != null }
                .groupBy { it.lessonId!! }
                .mapValues { (_, list) -> list.maxOf { it.score } }
        }

    suspend fun recordLetterAttempt(
        userId: Long,
        letter: String,
        correct: Boolean,
        confidence: Float,
    ) = withContext(Dispatchers.IO) {
        val current = practiceDao.getLetterMastery(userId, letter)
        val updated = LetterMasteryEntity(
            userId = userId,
            letter = letter,
            attempts = (current?.attempts ?: 0) + 1,
            corrects = (current?.corrects ?: 0) + if (correct) 1 else 0,
            totalConfidence = (current?.totalConfidence ?: 0f) + confidence.coerceIn(0f, 1f),
            lastPracticedMs = System.currentTimeMillis(),
        )
        practiceDao.upsertLetterMastery(updated)
    }

    suspend fun completeSession(
        userId: Long,
        mode: String,
        lessonId: String?,
        lessonTitle: String,
        score: Int,
        correctCount: Int,
        totalCount: Int,
        xpEarned: Int,
        durationSeconds: Int,
    ): Long = withContext(Dispatchers.IO) {
        val accuracy = if (totalCount > 0) (correctCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
        val id = practiceDao.insertSession(
            PracticeSessionEntity(
                userId = userId,
                mode = mode,
                lessonId = lessonId,
                lessonTitle = lessonTitle,
                score = score,
                correctCount = correctCount,
                totalCount = totalCount,
                accuracy = accuracy,
                xpEarned = xpEarned,
                durationSeconds = durationSeconds,
            )
        )
        if (xpEarned > 0) {
            userDao.addXp(userId, xpEarned)
        }
        val today = LocalDate.now().toEpochDay()
        val existing = activityDayDao.getDay(userId, today)
        activityDayDao.upsertDay(
            ActivityDayEntity(
                userId = userId,
                epochDay = today,
                actionsCount = (existing?.actionsCount ?: 0) + 1,
                xpEarned = (existing?.xpEarned ?: 0) + xpEarned,
            )
        )
        id
    }
}
