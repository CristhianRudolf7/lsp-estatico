package pe.uncp.senas.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import pe.uncp.senas.data.local.UserDao
import pe.uncp.senas.data.local.UserEntity
import pe.uncp.senas.data.preferences.SessionStore
import pe.uncp.senas.security.AuthValidator
import pe.uncp.senas.security.PasswordHasher

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

class AuthRepository(
    private val userDao: UserDao,
    private val prefs: SessionStore,
    private val historyRepository: HistoryRepository,
    private val nowMs: () -> Long = { System.currentTimeMillis() },
) {
    companion object {
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUser(): Flow<UserEntity?> = prefs.activeUserIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeById(id)
    }

    suspend fun register(
        fullName: String,
        dniRaw: String,
        password: String,
        confirmPassword: String,
    ): AuthResult = withContext(Dispatchers.IO) {
        AuthValidator.validateFullName(fullName)?.let { return@withContext AuthResult.Error(it) }
        AuthValidator.validateDni(dniRaw)?.let { return@withContext AuthResult.Error(it) }
        AuthValidator.validatePassword(password)?.let { return@withContext AuthResult.Error(it) }
        AuthValidator.validateConfirmPassword(password, confirmPassword)?.let { return@withContext AuthResult.Error(it) }

        val dni = AuthValidator.normalizeDni(dniRaw)
        if (userDao.findByDni(dni) != null) {
            return@withContext AuthResult.Error("Ya existe una cuenta registrada con el DNI $dni.")
        }

        val hashed = PasswordHasher.hash(password)
        val user = UserEntity(
            dni = dni,
            fullName = fullName.trim(),
            passwordHash = hashed.hash,
            passwordSalt = hashed.salt,
            createdAtMs = nowMs(),
        )
        val userId = userDao.insert(user)
        val created = user.copy(id = userId)
        historyRepository.seedQuickPhrasesIfEmpty(userId)
        prefs.setActiveUserId(userId)
        AuthResult.Success(created)
    }

    suspend fun login(dniRaw: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        AuthValidator.validateDni(dniRaw)?.let { return@withContext AuthResult.Error(it) }
        if (password.isEmpty()) return@withContext AuthResult.Error("Ingresa tu contraseña.")

        val dni = AuthValidator.normalizeDni(dniRaw)
        val user = userDao.findByDni(dni)
            ?: return@withContext AuthResult.Error("No encontramos una cuenta con el DNI $dni.")

        val now = nowMs()
        if (user.lockedUntilMs > now) {
            val remainingSec = ((user.lockedUntilMs - now + 999) / 1000).coerceAtLeast(1)
            return@withContext AuthResult.Error(
                "Cuenta bloqueada temporalmente por intentos fallidos. Intenta nuevamente en $remainingSec s."
            )
        }

        val valid = PasswordHasher.verify(password, user.passwordHash, user.passwordSalt)
        if (!valid) {
            val attempts = user.failedAttempts + 1
            val lockedUntil = if (attempts >= MAX_FAILED_ATTEMPTS) now + LOCKOUT_DURATION_MS else 0L
            userDao.update(
                user.copy(
                    failedAttempts = if (attempts >= MAX_FAILED_ATTEMPTS) 0 else attempts,
                    lockedUntilMs = lockedUntil,
                )
            )
            val msg = if (lockedUntil > 0L) {
                "Demasiados intentos fallidos. Espera 30 segundos antes de volver a intentar."
            } else {
                "Contraseña incorrecta. Te quedan ${MAX_FAILED_ATTEMPTS - attempts} intentos."
            }
            return@withContext AuthResult.Error(msg)
        }

        if (user.failedAttempts > 0 || user.lockedUntilMs > 0L) {
            userDao.update(user.copy(failedAttempts = 0, lockedUntilMs = 0L))
        }
        prefs.setActiveUserId(user.id)
        AuthResult.Success(user.copy(failedAttempts = 0, lockedUntilMs = 0L))
    }

    suspend fun updateFullName(userId: Long, newName: String): String? = withContext(Dispatchers.IO) {
        AuthValidator.validateFullName(newName)?.let { return@withContext it }
        userDao.updateFullName(userId, newName.trim())
        null
    }

    suspend fun logout() {
        prefs.setActiveUserId(null)
    }
}
