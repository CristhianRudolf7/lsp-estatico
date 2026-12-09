package pe.uncp.senas.ui

import android.os.Bundle
import android.os.Parcel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.uncp.senas.LspApplication
import pe.uncp.senas.data.local.ActivityDayDao
import pe.uncp.senas.data.local.ActivityDayEntity
import pe.uncp.senas.data.local.HistoryDao
import pe.uncp.senas.data.local.TranslationHistoryEntity
import pe.uncp.senas.data.local.UserDao
import pe.uncp.senas.data.local.UserEntity
import pe.uncp.senas.data.preferences.PreferencesRepository
import pe.uncp.senas.data.preferences.ThemeMode
import pe.uncp.senas.data.repository.AuthRepository
import pe.uncp.senas.data.repository.HistoryRepository
import pe.uncp.senas.ui.theme.SenasTheme

/**
 * Typed passwords must survive an activity recreation (rotation, theme or font change) while
 * never being written to the saved-instance-state bundle, and must be cleared when the form leaves.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthFormConfigChangeTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<LspApplication>()
    private val authRepo get() = AuthRepository(NoOpUserDao(), PreferencesRepository(app), HistoryRepository(NoOpHistoryDao(), NoOpActivityDao()))

    private fun ActivityScenario<ComponentActivity>.show(content: @Composable () -> Unit) {
        onActivity { it.setContent { SenasTheme(themeMode = ThemeMode.DARK) { content() } } }
        composeRule.waitForIdle()
    }

    private fun ActivityScenario<ComponentActivity>.savedStateBytes(): ByteArray {
        var bytes = ByteArray(0)
        onActivity { activity ->
            val bundle = Bundle()
            InstrumentationRegistry.getInstrumentation().callActivityOnSaveInstanceState(activity, bundle)
            val parcel = Parcel.obtain()
            try {
                bundle.writeToParcel(parcel, 0)
                bytes = parcel.marshall()
            } finally {
                parcel.recycle()
            }
        }
        return bytes
    }

    // Parcels may store strings as UTF-16 or UTF-8 depending on the runtime, so both are searched.
    private fun ByteArray.containsText(text: String): Boolean =
        listOf(Charsets.UTF_16LE, Charsets.UTF_8).any { charset ->
            val needle = text.toByteArray(charset)
            (0..size - needle.size).any { i -> needle.indices.all { j -> this[i + j] == needle[j] } }
        }

    /** Reveals the password if it is masked, then reports whether [text] is shown. */
    private fun revealedTextShown(text: String, showLabel: String): Boolean {
        if (composeRule.onAllNodesWithContentDescription(showLabel).fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onAllNodesWithContentDescription(showLabel)[0].performClick()
        }
        return composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun loginPasswordSurvivesRecreationButIsNotInSavedState() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            val login: @Composable () -> Unit = { LoginScreen(authRepo, onGoToRegister = {}, onAuthenticated = {}) }
            scenario.show(login)
            composeRule.onNodeWithText("DNI (8 dígitos)").performTextInput("71234567")
            composeRule.onNodeWithText("Contraseña").performTextInput("clave-login-9")

            val saved = scenario.savedStateBytes()
            assertTrue("control: the DNI field is part of the saved state", saved.containsText("71234567"))
            assertFalse("the password must never be written to the saved state", saved.containsText("clave-login-9"))

            scenario.recreate()
            scenario.show(login)
            assertTrue("password must survive the recreation", revealedTextShown("clave-login-9", "Mostrar contraseña"))
        }
    }

    @Test
    fun registerPasswordsSurviveRecreationButAreNotInSavedState() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            val register: @Composable () -> Unit = { RegisterScreen(authRepo, onGoToLogin = {}, onRegistered = {}) }
            scenario.show(register)
            composeRule.onNodeWithText("Contraseña (mín. 6 caracteres)").performTextInput("clave-registro-7")
            composeRule.onNodeWithText("Confirmar contraseña").performTextInput("clave-confirma-7")

            val saved = scenario.savedStateBytes()
            assertFalse(saved.containsText("clave-registro-7"))
            assertFalse(saved.containsText("clave-confirma-7"))

            scenario.recreate()
            scenario.show(register)
            // The show/hide toggle reveals both fields at once.
            assertTrue(revealedTextShown("clave-registro-7", "Mostrar"))
            assertEquals(1, composeRule.onAllNodesWithText("clave-confirma-7").fetchSemanticsNodes().size)
        }
    }

    @Test
    fun passwordIsClearedWhenTheFormLeavesTheScreen() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            val login: @Composable () -> Unit = { LoginScreen(authRepo, onGoToRegister = {}, onAuthenticated = {}) }
            scenario.show(login)
            composeRule.onNodeWithText("Contraseña").performTextInput("clave-salida-3")

            scenario.show { Text("Otra pantalla") }
            scenario.show(login)
            assertFalse("leaving the form must clear the password", revealedTextShown("clave-salida-3", "Mostrar contraseña"))
        }
    }

    private class NoOpUserDao : UserDao {
        override suspend fun insert(user: UserEntity) = 1L
        override suspend fun update(user: UserEntity) {}
        override suspend fun findByDni(dni: String): UserEntity? = null
        override suspend fun findById(id: Long): UserEntity? = null
        override fun observeById(id: Long): Flow<UserEntity?> = MutableStateFlow(null)
        override suspend fun addXp(userId: Long, delta: Int) {}
        override suspend fun updateFullName(userId: Long, fullName: String) {}
    }

    private class NoOpHistoryDao : HistoryDao {
        override suspend fun insert(item: TranslationHistoryEntity) = 1L
        override fun observeAll(userId: Long): Flow<List<TranslationHistoryEntity>> = MutableStateFlow(emptyList())
        override fun observeFavorites(userId: Long): Flow<List<TranslationHistoryEntity>> = MutableStateFlow(emptyList())
        override suspend fun countForUser(userId: Long) = 0
        override suspend fun setFavorite(id: Long, isFavorite: Boolean) {}
        override suspend fun deleteById(id: Long) {}
        override suspend fun clearNonFavorites(userId: Long) {}
    }

    private class NoOpActivityDao : ActivityDayDao {
        override fun observeActivityDays(userId: Long): Flow<List<ActivityDayEntity>> = MutableStateFlow(emptyList())
        override suspend fun getDay(userId: Long, epochDay: Long): ActivityDayEntity? = null
        override suspend fun upsertDay(day: ActivityDayEntity) {}
    }
}
