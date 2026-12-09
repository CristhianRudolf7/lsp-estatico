package pe.uncp.senas.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.uncp.senas.data.local.ActivityDayDao
import pe.uncp.senas.data.local.ActivityDayEntity
import pe.uncp.senas.data.local.HistoryDao
import pe.uncp.senas.data.local.LetterMasteryEntity
import pe.uncp.senas.data.local.PracticeDao
import pe.uncp.senas.data.local.PracticeSessionEntity
import pe.uncp.senas.data.local.TranslationHistoryEntity
import pe.uncp.senas.data.local.UserDao
import pe.uncp.senas.data.local.UserEntity

class RepositoryFlowTest {

    private class MemHistoryDao : HistoryDao {
        private val items = MutableStateFlow<List<TranslationHistoryEntity>>(emptyList())
        private var nextId = 1L
        override suspend fun insert(item: TranslationHistoryEntity): Long {
            val id = nextId++
            items.value = listOf(item.copy(id = id)) + items.value
            return id
        }
        override fun observeAll(userId: Long) = items.map { list -> list.filter { it.userId == userId } }
        override fun observeFavorites(userId: Long) = items.map { list -> list.filter { it.userId == userId && it.isFavorite } }
        override suspend fun countForUser(userId: Long) = items.value.count { it.userId == userId }
        override suspend fun setFavorite(id: Long, isFavorite: Boolean) {
            items.value = items.value.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
        }
        override suspend fun deleteById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
        override suspend fun clearNonFavorites(userId: Long) {
            items.value = items.value.filterNot { it.userId == userId && !it.isFavorite }
        }
    }

    private class MemActivityDao : ActivityDayDao {
        private val days = MutableStateFlow<List<ActivityDayEntity>>(emptyList())
        override fun observeActivityDays(userId: Long) = days.map { list -> list.filter { it.userId == userId } }
        override suspend fun getDay(userId: Long, epochDay: Long) = days.value.firstOrNull { it.userId == userId && it.epochDay == epochDay }
        override suspend fun upsertDay(day: ActivityDayEntity) {
            days.value = days.value.filterNot { it.userId == day.userId && it.epochDay == day.epochDay } + day
        }
    }

    private class MemPracticeDao : PracticeDao {
        private val sessions = MutableStateFlow<List<PracticeSessionEntity>>(emptyList())
        private val mastery = MutableStateFlow<List<LetterMasteryEntity>>(emptyList())
        private var nextId = 1L
        override suspend fun insertSession(session: PracticeSessionEntity): Long {
            val id = nextId++
            sessions.value = listOf(session.copy(id = id)) + sessions.value
            return id
        }
        override fun observeRecentSessions(userId: Long, limit: Int) =
            sessions.map { list -> list.filter { it.userId == userId }.take(limit) }
        override fun observeAllSessions(userId: Long) =
            sessions.map { list -> list.filter { it.userId == userId } }
        override fun observeLetterMastery(userId: Long) =
            mastery.map { list -> list.filter { it.userId == userId } }
        override suspend fun getLetterMastery(userId: Long, letter: String) =
            mastery.value.firstOrNull { it.userId == userId && it.letter == letter }
        override suspend fun upsertLetterMastery(item: LetterMasteryEntity) {
            mastery.value = mastery.value.filterNot { it.userId == item.userId && it.letter == item.letter } + item
        }
    }

    private class MemUserDao : UserDao {
        var xpTotal = 0
        override suspend fun insert(user: UserEntity) = 1L
        override suspend fun update(user: UserEntity) {}
        override suspend fun findByDni(dni: String): UserEntity? = null
        override suspend fun findById(id: Long): UserEntity? = null
        override fun observeById(id: Long): Flow<UserEntity?> = MutableStateFlow(null)
        override suspend fun addXp(userId: Long, delta: Int) { xpTotal += delta }
        override suspend fun updateFullName(userId: Long, fullName: String) {}
    }

    @Test
    fun historySaveSearchFavoriteAndDelete() = runTest {
        val repo = HistoryRepository(MemHistoryDao(), MemActivityDao())
        val uid = 1L

        repo.seedQuickPhrasesIfEmpty(uid)
        val initial = repo.observeHistory(uid).first()
        assertTrue(initial.size >= 5)

        val id = repo.saveTranslation(uid, "BUENAS TARDES", source = "CAMERA", isFavorite = false)
        val search = repo.observeHistory(uid, query = "tardes").first()
        assertEquals(1, search.size)
        assertEquals("BUENAS TARDES", search.first().text)

        repo.toggleFavorite(id, true)
        val favs = repo.observeHistory(uid, query = "tardes", favoritesOnly = true).first()
        assertEquals(1, favs.size)

        repo.deleteItem(id)
        val afterDelete = repo.observeHistory(uid, query = "tardes").first()
        assertTrue(afterDelete.isEmpty())
    }

    @Test
    fun practiceSessionUpdatesMasteryStreakAndXp() = runTest {
        val userDao = MemUserDao()
        val repo = PracticeRepository(MemPracticeDao(), MemActivityDao(), userDao)
        val uid = 1L

        // 3 correct attempts on letter A -> mastered
        repeat(3) {
            repo.recordLetterAttempt(uid, "A", correct = true, confidence = 0.92f)
        }
        repo.recordLetterAttempt(uid, "B", correct = true, confidence = 0.85f)
        repo.recordLetterAttempt(uid, "B", correct = false, confidence = 0.2f)

        repo.completeSession(
            userId = uid,
            mode = "TIMED_CHALLENGE",
            lessonId = null,
            lessonTitle = "Reto Contrarreloj 60s",
            score = 460,
            correctCount = 4,
            totalCount = 5,
            xpEarned = 60,
            durationSeconds = 60,
        )

        val summary = repo.observeProgressSummary(uid).first()
        assertEquals(1, summary.masteredCount)
        assertEquals(1, summary.inProgressCount)
        assertEquals(22, summary.notStartedCount)
        assertEquals(0.8f, summary.averageAccuracy, 0.001f)
        assertEquals(460, summary.bestTimedScore)
        assertEquals(1, summary.streak.currentStreak)
        assertTrue(summary.streak.practicedToday)
        assertEquals(60, userDao.xpTotal)
    }
}
