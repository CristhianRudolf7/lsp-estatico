package pe.uncp.senas

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.uncp.senas.data.local.UserEntity
import pe.uncp.senas.data.preferences.AppSettings
import pe.uncp.senas.data.preferences.ThemeMode
import pe.uncp.senas.domain.MasteryCalculator
import pe.uncp.senas.domain.PracticeCurriculum
import pe.uncp.senas.domain.ProgressSummary
import pe.uncp.senas.domain.StreakCalculator
import pe.uncp.senas.ui.ActivePractice
import pe.uncp.senas.ui.FloatingNav
import pe.uncp.senas.ui.LoginScreen
import pe.uncp.senas.ui.OnboardingScreen
import pe.uncp.senas.ui.PermissionScreen
import pe.uncp.senas.ui.PhrasesScreen
import pe.uncp.senas.ui.PracticeHubScreen
import pe.uncp.senas.ui.PracticeSessionScreen
import pe.uncp.senas.ui.ProfileSettingsScreen
import pe.uncp.senas.ui.ProgressDashboardScreen
import pe.uncp.senas.ui.RegisterScreen
import pe.uncp.senas.ui.Tab
import pe.uncp.senas.ui.TranslateScreen
import pe.uncp.senas.ui.theme.SenasTheme
import pe.uncp.senas.ui.theme.SenasThemeTokens

class MainActivity : ComponentActivity() {
    private val vm: TranslatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val container = (application as LspApplication).container
        setContent {
            val settings by container.preferences.settings.collectAsStateWithLifecycle(initialValue = null)
            val effectiveTheme = settings?.themeMode ?: ThemeMode.DARK
            val systemDark = isSystemInDarkTheme()
            val isDark = when (effectiveTheme) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            SenasTheme(themeMode = effectiveTheme) {
                if (settings == null) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(SenasThemeTokens.colors.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = SenasThemeTokens.colors.violet)
                    }
                } else {
                    RootApp(vm = vm, container = container, settings = settings!!)
                }
            }
        }
    }
}

@Composable
private fun RootApp(
    vm: TranslatorViewModel,
    container: AppContainer,
    settings: AppSettings,
) {
    val scope = rememberCoroutineScope()
    val currentUser by container.authRepository.observeCurrentUser().collectAsStateWithLifecycle(initialValue = null)
    var showRegister by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(settings.ttsSpeed, settings.ttsPitch, settings.hapticEnabled) {
        vm.applySettings(settings)
    }

    when {
        !settings.onboardingCompleted -> {
            OnboardingScreen(
                onFinish = {
                    scope.launch { container.preferences.setOnboardingCompleted(true) }
                },
            )
        }
        currentUser == null -> {
            if (showRegister) {
                RegisterScreen(
                    authRepository = container.authRepository,
                    onGoToLogin = { showRegister = false },
                    onRegistered = { showRegister = false },
                )
            } else {
                LoginScreen(
                    authRepository = container.authRepository,
                    onGoToRegister = { showRegister = true },
                    onAuthenticated = { showRegister = false },
                )
            }
        }
        else -> {
            MainAuthenticatedApp(
                user = currentUser!!,
                vm = vm,
                container = container,
                settings = settings,
                onLoggedOut = {
                    vm.clearPhrase()
                    showRegister = false
                },
            )
        }
    }
}

@Composable
private fun MainAuthenticatedApp(
    user: UserEntity,
    vm: TranslatorViewModel,
    container: AppContainer,
    settings: AppSettings,
    onLoggedOut: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val scope = rememberCoroutineScope()

    var tab by rememberSaveable { mutableStateOf(Tab.Translate) }
    var activePractice by remember { mutableStateOf<ActivePractice?>(null) }
    var granted by rememberSaveable { mutableStateOf(hasCamera(context)) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        asked = true
    }

    // Si el usuario concede el permiso desde Ajustes, lo detectamos al volver.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = hasCamera(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val emptyProgress = remember {
        ProgressSummary(
            masteredCount = 0,
            inProgressCount = 0,
            notStartedCount = PracticeCurriculum.recognizedLetters.size,
            totalRecognizable = PracticeCurriculum.recognizedLetters.size,
            averageAccuracy = 0f,
            totalSessions = 0,
            bestTimedScore = 0,
            letterGrid = MasteryCalculator.buildLetterGrid(emptyList()),
            streak = StreakCalculator.compute(emptyMap()),
        )
    }

    val progress by remember(user.id) {
        container.practiceRepository.observeProgressSummary(user.id)
    }.collectAsStateWithLifecycle(initialValue = emptyProgress)

    val bestLessonScores by remember(user.id) {
        container.practiceRepository.observeBestLessonScores(user.id)
    }.collectAsStateWithLifecycle(initialValue = emptyMap())

    val recentSessions by remember(user.id) {
        container.practiceRepository.observeRecentSessions(user.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val state by vm.state.collectAsStateWithLifecycle()
    val voiceOn by vm.voiceOn.collectAsStateWithLifecycle()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentInset = navBottom + 86.dp

    val permanentlyDenied = asked && !activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
    val requestCameraOrSettings = {
        if (permanentlyDenied) {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
            )
        } else {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if (activePractice != null) {
        PracticeSessionScreen(
            mode = activePractice!!,
            userId = user.id,
            vm = vm,
            practiceRepository = container.practiceRepository,
            hasCameraPermission = granted,
            cameraPermanentlyDenied = permanentlyDenied,
            onRequestCamera = requestCameraOrSettings,
            onClose = { activePractice = null },
        )
        return
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(SenasThemeTokens.colors.background)
    ) {
        Crossfade(tab, label = "mainTab") { current ->
            when (current) {
                Tab.Translate -> if (granted) {
                    TranslateScreen(
                        vm = vm,
                        state = state,
                        voiceOn = voiceOn,
                        onSavePhrase = { text, asFavorite ->
                            scope.launch {
                                container.historyRepository.saveTranslation(
                                    userId = user.id,
                                    text = text,
                                    source = "CAMERA",
                                    isFavorite = asFavorite,
                                )
                            }
                        },
                        bottomInset = contentInset,
                    )
                } else {
                    PermissionScreen(
                        permanentlyDenied = permanentlyDenied,
                        onRequest = requestCameraOrSettings,
                        bottomInset = contentInset,
                    )
                }

                Tab.Practice -> PracticeHubScreen(
                    progress = progress,
                    bestLessonScores = bestLessonScores,
                    onStartPractice = { activePractice = it },
                    onSpeak = vm::say,
                    bottomInset = contentInset,
                )

                Tab.Phrases -> PhrasesScreen(
                    userId = user.id,
                    historyRepository = container.historyRepository,
                    onSpeak = vm::say,
                    bottomInset = contentInset,
                )

                Tab.Progress -> ProgressDashboardScreen(
                    progress = progress,
                    recentSessions = recentSessions,
                    bottomInset = contentInset,
                )

                Tab.Profile -> ProfileSettingsScreen(
                    user = user,
                    progress = progress,
                    settings = settings,
                    prefsRepository = container.preferences,
                    authRepository = container.authRepository,
                    onSpeakSample = vm::say,
                    onTestHaptic = vm::tickSuccess,
                    onLoggedOut = onLoggedOut,
                    bottomInset = contentInset,
                )
            }
        }

        FloatingNav(
            current = tab,
            onSelect = { tab = it },
            overCamera = tab == Tab.Translate && granted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBottom + 12.dp),
        )
    }
}

private fun hasCamera(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
