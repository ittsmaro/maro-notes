package maro.notes.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("maro_settings", Context.MODE_PRIVATE)

    val themeMode = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", "SYSTEM")!!) }.getOrDefault(ThemeMode.SYSTEM)
    )
    val accent = MutableStateFlow(prefs.getString("accent", "yellow") ?: "yellow")

    /** "system", "en" or "ar". */
    val language = MutableStateFlow(prefs.getString("language", "system") ?: "system")

    /** Ask for the fingerprint, face unlock or screen lock before the app opens. */
    val appLock = MutableStateFlow(prefs.getBoolean("appLock", false))

    fun setTheme(mode: ThemeMode) {
        prefs.edit().putString("theme", mode.name).apply()
        themeMode.value = mode
    }

    fun setLanguage(code: String) {
        prefs.edit().putString("language", code).apply()
        language.value = code
    }

    fun setAppLock(enabled: Boolean) {
        prefs.edit().putBoolean("appLock", enabled).apply()
        appLock.value = enabled
    }

    fun setAccent(id: String) {
        prefs.edit().putString("accent", id).apply()
        accent.value = id
    }
}

object Graph {
    lateinit var repo: NotesRepository
    lateinit var settings: SettingsStore

    fun init(context: Context) {
        repo = NotesRepository(context.applicationContext)
        settings = SettingsStore(context.applicationContext)
    }
}
