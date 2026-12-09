package pe.uncp.senas.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import pe.uncp.senas.data.local.ActivityDayDao
import pe.uncp.senas.data.local.ActivityDayEntity
import pe.uncp.senas.data.local.HistoryDao
import pe.uncp.senas.data.local.TranslationHistoryEntity
import pe.uncp.senas.domain.QuickPhrases
import java.time.LocalDate

class HistoryRepository(
    private val historyDao: HistoryDao,
    private val activityDayDao: ActivityDayDao,
) {
    fun observeHistory(
        userId: Long,
        query: String = "",
        favoritesOnly: Boolean = false,
    ): Flow<List<TranslationHistoryEntity>> {
        val base = if (favoritesOnly) historyDao.observeFavorites(userId) else historyDao.observeAll(userId)
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return base
        return base.map { list ->
            list.filter { it.text.contains(trimmed, ignoreCase = true) }
        }
    }

    suspend fun saveTranslation(
        userId: Long,
        text: String,
        source: String,
        isFavorite: Boolean = false,
    ): Long = withContext(Dispatchers.IO) {
        val clean = text.trim()
        require(clean.isNotEmpty()) { "El texto no puede estar vacío." }
        val id = historyDao.insert(
            TranslationHistoryEntity(
                userId = userId,
                text = clean,
                source = source,
                isFavorite = isFavorite,
            )
        )
        recordActivityToday(userId, xpDelta = 0)
        id
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        historyDao.setFavorite(id, isFavorite)
    }

    suspend fun deleteItem(id: Long) = withContext(Dispatchers.IO) {
        historyDao.deleteById(id)
    }

    suspend fun clearNonFavorites(userId: Long) = withContext(Dispatchers.IO) {
        historyDao.clearNonFavorites(userId)
    }

    suspend fun seedQuickPhrasesIfEmpty(userId: Long) = withContext(Dispatchers.IO) {
        if (historyDao.countForUser(userId) > 0) return@withContext
        val now = System.currentTimeMillis()
        QuickPhrases.defaults.forEachIndexed { idx, phrase ->
            historyDao.insert(
                TranslationHistoryEntity(
                    userId = userId,
                    text = phrase,
                    source = "QUICK_PHRASE",
                    isFavorite = true,
                    createdAtMs = now - idx * 1000L,
                )
            )
        }
    }

    private suspend fun recordActivityToday(userId: Long, xpDelta: Int) {
        val today = LocalDate.now().toEpochDay()
        val existing = activityDayDao.getDay(userId, today)
        activityDayDao.upsertDay(
            ActivityDayEntity(
                userId = userId,
                epochDay = today,
                actionsCount = (existing?.actionsCount ?: 0) + 1,
                xpEarned = (existing?.xpEarned ?: 0) + xpDelta,
            )
        )
    }
}
