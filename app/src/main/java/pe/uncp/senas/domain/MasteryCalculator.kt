package pe.uncp.senas.domain

import pe.uncp.senas.data.local.LetterMasteryEntity

enum class MasteryStatus {
    NOT_STARTED,
    IN_PROGRESS,
    MASTERED,
}

data class LetterMasteryUi(
    val letter: String,
    val attempts: Int,
    val corrects: Int,
    val accuracy: Float,
    val status: MasteryStatus,
)

data class ProgressSummary(
    val masteredCount: Int,
    val inProgressCount: Int,
    val notStartedCount: Int,
    val totalRecognizable: Int,
    val averageAccuracy: Float,
    val totalSessions: Int,
    val bestTimedScore: Int,
    val letterGrid: List<LetterMasteryUi>,
    val streak: StreakSummary,
)

object MasteryCalculator {
    const val MIN_CORRECTS_FOR_MASTERY = 3
    const val MIN_ACCURACY_FOR_MASTERY = 0.75f

    fun statusFor(corrects: Int, attempts: Int): MasteryStatus {
        if (attempts <= 0) return MasteryStatus.NOT_STARTED
        val accuracy = corrects.toFloat() / attempts.toFloat()
        return if (corrects >= MIN_CORRECTS_FOR_MASTERY && accuracy >= MIN_ACCURACY_FOR_MASTERY) {
            MasteryStatus.MASTERED
        } else {
            MasteryStatus.IN_PROGRESS
        }
    }

    fun buildLetterGrid(records: List<LetterMasteryEntity>): List<LetterMasteryUi> {
        val byLetter = records.associateBy { it.letter }
        return PracticeCurriculum.recognizedLetters.map { letter ->
            val rec = byLetter[letter]
            val attempts = rec?.attempts ?: 0
            val corrects = rec?.corrects ?: 0
            val accuracy = if (attempts > 0) corrects.toFloat() / attempts.toFloat() else 0f
            LetterMasteryUi(
                letter = letter,
                attempts = attempts,
                corrects = corrects,
                accuracy = accuracy,
                status = statusFor(corrects, attempts),
            )
        }
    }

    fun averageAccuracy(records: List<LetterMasteryEntity>): Float {
        val totalAttempts = records.sumOf { it.attempts }
        if (totalAttempts <= 0) return 0f
        val totalCorrects = records.sumOf { it.corrects }
        return (totalCorrects.toFloat() / totalAttempts.toFloat()).coerceIn(0f, 1f)
    }
}
