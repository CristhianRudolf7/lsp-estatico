package pe.uncp.senas.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pe.uncp.senas.LspApplication
import pe.uncp.senas.data.local.ActivityDayDao
import pe.uncp.senas.data.local.ActivityDayEntity
import pe.uncp.senas.data.local.HistoryDao
import pe.uncp.senas.data.local.TranslationHistoryEntity
import pe.uncp.senas.data.local.UserDao
import pe.uncp.senas.data.local.UserEntity
import pe.uncp.senas.data.preferences.AppSettings
import pe.uncp.senas.data.preferences.PreferencesRepository
import pe.uncp.senas.data.preferences.ThemeMode
import pe.uncp.senas.data.repository.AuthRepository
import pe.uncp.senas.data.repository.HistoryRepository
import pe.uncp.senas.domain.MasteryCalculator
import pe.uncp.senas.domain.PracticeCurriculum
import pe.uncp.senas.domain.ProgressSummary
import pe.uncp.senas.domain.StreakCalculator
import pe.uncp.senas.ui.theme.SenasTheme
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class SmallScreenUiVerificationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun saveScreenshot(name: String) {
        composeRule.waitForIdle()
        val outDir = File(System.getProperty("user.dir"), "build/verificacion-ui").canonicalFile
        outDir.mkdirs()
        val outFile = File(outDir, name)
        composeRule.runOnIdle {
            val view = composeRule.activity.window.decorView
            val w = view.width.coerceAtLeast(1)
            val h = view.height.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            bitmap.recycle()
        }
        assertTrue("Screenshot $name should be written and non-empty", outFile.exists() && outFile.length() > 1_000L)
    }

    @Test
    fun practicePermissionGateShowsCloseButtonWithoutOverlapAt360dp() {
        var closed = false
        var requested = false

        composeRule.setContent {
            SenasTheme(themeMode = ThemeMode.DARK) {
                PracticeCameraPermissionGate(
                    permanentlyDenied = true,
                    onRequestCamera = { requested = true },
                    onClose = { closed = true },
                )
            }
        }

        val closeNode = composeRule.onNodeWithContentDescription("Cerrar")
        val actionNode = composeRule.onNodeWithText("Abrir ajustes")

        closeNode.assertIsDisplayed()
        actionNode.assertIsDisplayed()

        val closeBounds = closeNode.getUnclippedBoundsInRoot()
        val actionBounds = actionNode.getUnclippedBoundsInRoot()

        // Close button sits cleanly inside 360dp viewport and well above the CTA button.
        assertTrue("Close button must be inside 360dp width", closeBounds.left >= 0.dp && closeBounds.right <= 360.dp)
        assertTrue("Close button must not overlap CTA button", closeBounds.bottom < actionBounds.top)

        saveScreenshot("practice-permission-close-360dp.png")

        actionNode.performClick()
        assertTrue("Action button should invoke onRequestCamera", requested)

        closeNode.performClick()
        assertTrue("Close button should invoke onClose", closed)
    }

    @Test
    fun reminderFilterChipsScrollHorizontallyAndReachLastChipAt360dp() {
        val app = ApplicationProvider.getApplicationContext<LspApplication>()
        val prefs = PreferencesRepository(app)
        val dummyHistoryRepo = HistoryRepository(NoOpHistoryDao(), NoOpActivityDao())
        val authRepo = AuthRepository(NoOpUserDao(), prefs, dummyHistoryRepo)

        val user = UserEntity(
            id = 1L,
            dni = "71234567",
            fullName = "María Quispe",
            passwordHash = "hash",
            passwordSalt = "salt",
            totalXp = 220,
        )
        val progress = ProgressSummary(
            masteredCount = 6,
            inProgressCount = 5,
            notStartedCount = 13,
            totalRecognizable = PracticeCurriculum.recognizedLetters.size,
            averageAccuracy = 0.84f,
            totalSessions = 4,
            bestTimedScore = 520,
            letterGrid = MasteryCalculator.buildLetterGrid(emptyList()),
            streak = StreakCalculator.compute(emptyMap()),
        )

        composeRule.setContent {
            SenasTheme(themeMode = ThemeMode.DARK) {
                ProfileSettingsScreen(
                    user = user,
                    progress = progress,
                    settings = AppSettings(themeMode = ThemeMode.DARK, reminderHour = 19, reminderMinute = 0),
                    prefsRepository = prefs,
                    authRepository = authRepo,
                    onSpeakSample = {},
                    onTestHaptic = {},
                    onLoggedOut = {},
                    bottomInset = 86.dp,
                )
            }
        }

        // Switch to "Ajustes" sub-tab
        composeRule.onNodeWithText("Ajustes").performClick()

        // Scroll vertically in LazyColumn until the reminder schedule section is visible
        composeRule.onNodeWithText("Enviar notificación de prueba").performScrollTo()
        composeRule.onNodeWithText("Horario preferido").assertIsDisplayed()

        // Verify all 4 preset chips exist and scroll horizontally to the last chip ("21:00")
        composeRule.onNodeWithText("08:00").assertIsDisplayed()
        composeRule.onNodeWithText("14:00").assertIsDisplayed()
        composeRule.onNodeWithText("19:00").assertIsDisplayed()

        val lastChip = composeRule.onNodeWithText("21:00")
        lastChip.performScrollTo()
        lastChip.assertIsDisplayed()

        val lastChipBounds = lastChip.getUnclippedBoundsInRoot()
        assertTrue(
            "Last chip 21:00 should be reachable and clickable within 360dp viewport (bounds=$lastChipBounds)",
            lastChipBounds.right <= 360.dp && lastChipBounds.left >= 0.dp,
        )

        saveScreenshot("settings-reminder-chips-360dp.png")
        lastChip.performClick()
    }

    // Android "Normal", "Grande" (1.15), an intermediate 1.25 and the largest 2.0 font sizes.
    @Test fun progressLabelsStayWholeAtNormalFont() = checkProgressLabelsAt(1.0f)

    @Test fun progressLabelsStayWholeAtLargeFont115() = checkProgressLabelsAt(1.15f)

    @Test fun progressLabelsStayWholeAtFont125() = checkProgressLabelsAt(1.25f)

    @Test fun progressLabelsStayWholeWithLargestSystemFont() = checkProgressLabelsAt(2.0f)

    private fun checkProgressLabelsAt(fontScale: Float) {
        val grid = MasteryCalculator.buildLetterGrid(emptyList())
        val progress = ProgressSummary(
            masteredCount = 8,
            inProgressCount = 4,
            notStartedCount = 12,
            totalRecognizable = PracticeCurriculum.recognizedLetters.size,
            averageAccuracy = 0.68f,
            totalSessions = 9,
            bestTimedScore = 540,
            letterGrid = grid,
            streak = StreakCalculator.compute(emptyMap()),
        )

        composeRule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = fontScale)) {
                SenasTheme(themeMode = ThemeMode.DARK) {
                    ProgressDashboardScreen(progress = progress, recentSessions = emptyList(), bottomInset = 16.dp)
                }
            }
        }

        saveScreenshot("progress-kpis-fontscale-${fontScale}x-360dp.png")

        // "Dominadas" also titles a KPI card, so every node with each label is checked.
        val labels = listOf("Dominadas", "Precisión", "Racha diaria", "Contrarreloj", "En progreso", "Por practicar")
        labels.forEach { label ->
            // Lazy items below the fold are composed only after scrolling to them.
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(label))
            val nodes = composeRule.onAllNodesWithText(label)
            val count = nodes.fetchSemanticsNodes().size
            assertTrue("'$label' must be rendered", count > 0)
            (0 until count).forEach { i -> checkLabelNotClipped(label, nodes[i], fontScale) }
        }
        composeRule.onNodeWithText("12 letras").performScrollTo().assertIsDisplayed()

        saveScreenshot("progress-legend-fontscale-${fontScale}x-360dp.png")
    }

    private fun checkLabelNotClipped(label: String, node: SemanticsNodeInteraction, fontScale: Float) {
        node.performScrollTo()
        node.assertIsDisplayed()
        val layouts = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        // Allow 1px for sub-pixel rounding between the paragraph and the laid-out node.
        val lineRight = layout.getLineRight(layout.lineCount - 1)
        assertTrue(
            "'$label' must not be clipped at fontScale $fontScale (line=$lineRight size=${layout.size})",
            !layout.didOverflowHeight && lineRight <= layout.size.width + 1f && !layout.isLineEllipsized(layout.lineCount - 1),
        )
        assertTrue("'$label' must stay on one line at fontScale $fontScale, not split mid-word (lines=${layout.lineCount})", layout.lineCount == 1)
        val bounds = node.getUnclippedBoundsInRoot()
        assertTrue("'$label' must fit inside 360dp (bounds=$bounds)", bounds.left >= 0.dp && bounds.right <= 360.dp)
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
