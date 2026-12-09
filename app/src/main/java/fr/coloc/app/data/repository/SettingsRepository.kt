package fr.coloc.app.data.repository

import android.content.SharedPreferences
import fr.coloc.app.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SettingsRepository(
    private val prefs: SharedPreferences? = null,
    private val applyTheme: (ThemeMode) -> Unit = {},
) {
    private val themeState = MutableStateFlow(
        prefs?.getString(THEME, null)?.let { saved -> ThemeMode.entries.find { it.name == saved } } ?: ThemeMode.SYSTEM,
    )
    val theme: StateFlow<ThemeMode> = themeState.asStateFlow()

    fun restore() = applyTheme(themeState.value)

    fun setTheme(mode: ThemeMode) {
        themeState.value = mode
        prefs?.edit()?.putString(THEME, mode.name)?.apply()
        applyTheme(mode)
    }

    private companion object {
        const val THEME = "theme"
    }
}
