package fr.coloc.app.data.repository

import android.content.SharedPreferences
import fr.coloc.app.data.model.AppLanguage
import fr.coloc.app.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SettingsRepository(
    private val prefs: SharedPreferences? = null,
    private val applyTheme: (ThemeMode) -> Unit = {},
    private val applyLanguage: (AppLanguage) -> Unit = {},
    currentLanguage: () -> AppLanguage = { AppLanguage.FR },
) {
    private val themeState = MutableStateFlow(
        prefs?.getString(THEME, null)?.let { saved -> ThemeMode.entries.find { it.name == saved } } ?: ThemeMode.SYSTEM,
    )
    val theme: StateFlow<ThemeMode> = themeState.asStateFlow()

    private val languageState by lazy { MutableStateFlow(currentLanguage()) }
    val language: StateFlow<AppLanguage> get() = languageState.asStateFlow()

    fun restore() = applyTheme(themeState.value)

    fun setTheme(mode: ThemeMode) {
        themeState.value = mode
        prefs?.edit()?.putString(THEME, mode.name)?.apply()
        applyTheme(mode)
    }

    fun setLanguage(language: AppLanguage) {
        if (languageState.value == language) return
        languageState.value = language
        applyLanguage(language)
    }

    private companion object {
        const val THEME = "theme"
    }
}
