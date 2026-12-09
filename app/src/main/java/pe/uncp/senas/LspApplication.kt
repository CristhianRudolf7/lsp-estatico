package pe.uncp.senas

import android.app.Application
import pe.uncp.senas.data.local.AppDatabase
import pe.uncp.senas.data.preferences.PreferencesRepository
import pe.uncp.senas.data.repository.AuthRepository
import pe.uncp.senas.data.repository.HistoryRepository
import pe.uncp.senas.data.repository.PracticeRepository

class AppContainer(application: Application) {
    val database: AppDatabase = AppDatabase.getInstance(application)
    val preferences: PreferencesRepository = PreferencesRepository(application)
    val historyRepository: HistoryRepository = HistoryRepository(
        historyDao = database.historyDao(),
        activityDayDao = database.activityDayDao(),
    )
    val authRepository: AuthRepository = AuthRepository(
        userDao = database.userDao(),
        prefs = preferences,
        historyRepository = historyRepository,
    )
    val practiceRepository: PracticeRepository = PracticeRepository(
        practiceDao = database.practiceDao(),
        activityDayDao = database.activityDayDao(),
        userDao = database.userDao(),
    )
}

class LspApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
