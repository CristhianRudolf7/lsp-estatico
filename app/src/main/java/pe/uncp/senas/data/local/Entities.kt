package pe.uncp.senas.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["dni"], unique = true)],
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dni: String,
    val fullName: String,
    val passwordHash: String,
    val passwordSalt: String,
    val totalXp: Int = 0,
    val failedAttempts: Int = 0,
    val lockedUntilMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "translation_history",
    indices = [Index(value = ["userId", "createdAtMs"])],
)
data class TranslationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val text: String,
    val source: String, // "CAMERA", "TEXT_TO_SIGN", "QUICK_PHRASE"
    val isFavorite: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "practice_sessions",
    indices = [Index(value = ["userId", "completedAtMs"])],
)
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val mode: String, // "LESSON", "TIMED_CHALLENGE"
    val lessonId: String?,
    val lessonTitle: String,
    val score: Int,
    val correctCount: Int,
    val totalCount: Int,
    val accuracy: Float,
    val xpEarned: Int,
    val durationSeconds: Int,
    val completedAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "letter_mastery",
    primaryKeys = ["userId", "letter"],
)
data class LetterMasteryEntity(
    val userId: Long,
    val letter: String,
    val attempts: Int = 0,
    val corrects: Int = 0,
    val totalConfidence: Float = 0f,
    val lastPracticedMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "activity_days",
    primaryKeys = ["userId", "epochDay"],
)
data class ActivityDayEntity(
    val userId: Long,
    val epochDay: Long,
    val actionsCount: Int = 0,
    val xpEarned: Int = 0,
)
