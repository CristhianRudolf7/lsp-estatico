package pe.uncp.senas.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.uncp.senas.data.local.ActivityDayDao
import pe.uncp.senas.data.local.ActivityDayEntity
import pe.uncp.senas.data.local.HistoryDao
import pe.uncp.senas.data.local.TranslationHistoryEntity
import pe.uncp.senas.data.local.UserDao
import pe.uncp.senas.data.local.UserEntity
import pe.uncp.senas.data.preferences.SessionStore

class AuthRepositoryTest {

    private class FakeSessionStore : SessionStore {
        private val flow = MutableStateFlow<Long?>(null)
        override val activeUserIdFlow: Flow<Long?> = flow
        override suspend fun setActiveUserId(userId: Long?) {
            flow.value = userId
        }
    }

    private class FakeUserDao : UserDao {
        private val users = MutableStateFlow<List<UserEntity>>(emptyList())
        private var nextId = 1L

        override suspend fun insert(user: UserEntity): Long {
            val id = nextId++
            users.value = users.value + user.copy(id = id)
            return id
        }

        override suspend fun update(user: UserEntity) {
            users.value = users.value.map { if (it.id == user.id) user else it }
        }

        override suspend fun findByDni(dni: String): UserEntity? = users.value.firstOrNull { it.dni == dni }
        override suspend fun findById(id: Long): UserEntity? = users.value.firstOrNull { it.id == id }
        override fun observeById(id: Long): Flow<UserEntity?> = users.map { list -> list.firstOrNull { it.id == id } }
        override suspend fun addXp(userId: Long, delta: Int) {
            users.value = users.value.map { if (it.id == userId) it.copy(totalXp = it.totalXp + delta) else it }
        }
        override suspend fun updateFullName(userId: Long, fullName: String) {
            users.value = users.value.map { if (it.id == userId) it.copy(fullName = fullName) else it }
        }
    }

    private class FakeHistoryDao : HistoryDao {
        val items = MutableStateFlow<List<TranslationHistoryEntity>>(emptyList())
        private var nextId = 1L
        override suspend fun insert(item: TranslationHistoryEntity): Long {
            val id = nextId++
            items.value = items.value + item.copy(id = id)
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

    private class FakeActivityDao : ActivityDayDao {
        private val days = MutableStateFlow<List<ActivityDayEntity>>(emptyList())
        override fun observeActivityDays(userId: Long) = days.map { list -> list.filter { it.userId == userId } }
        override suspend fun getDay(userId: Long, epochDay: Long) = days.value.firstOrNull { it.userId == userId && it.epochDay == epochDay }
        override suspend fun upsertDay(day: ActivityDayEntity) {
            days.value = days.value.filterNot { it.userId == day.userId && it.epochDay == day.epochDay } + day
        }
    }

    @Test
    fun registerLoginDuplicateAndLockoutFlow() = runTest {
        var clock = 1_000_000L
        val userDao = FakeUserDao()
        val historyDao = FakeHistoryDao()
        val session = FakeSessionStore()
        val historyRepo = HistoryRepository(historyDao, FakeActivityDao())
        val auth = AuthRepository(userDao, session, historyRepo, nowMs = { clock })

        // Register valid user with 8-digit DNI
        val reg = auth.register("Carlos Mendoza", "71234567", "clave123", "clave123")
        assertTrue(reg is AuthResult.Success)
        val user = (reg as AuthResult.Success).user
        assertEquals("71234567", user.dni)
        assertTrue(historyDao.countForUser(user.id) >= 5) // quick phrases seeded
        assertNotNull(auth.observeCurrentUser().first())

        // Duplicate DNI rejected
        val dup = auth.register("Otro Nombre", "71234567", "clave123", "clave123")
        assertTrue(dup is AuthResult.Error)

        // Logout clears session
        auth.logout()
        assertNull(auth.observeCurrentUser().first())

        // 5 failed attempts trigger 30s lockout
        repeat(5) {
            val res = auth.login("71234567", "incorrecta")
            assertTrue(res is AuthResult.Error)
        }
        val blocked = auth.login("71234567", "clave123")
        assertTrue(blocked is AuthResult.Error)
        assertTrue((blocked as AuthResult.Error).message.contains("bloqueada"))

        // Advance clock past 30s lockout -> login succeeds
        clock += 31_000L
        val ok = auth.login("71234567", "clave123")
        assertTrue(ok is AuthResult.Success)
        assertEquals("Carlos Mendoza", auth.observeCurrentUser().first()?.fullName)
    }
}
