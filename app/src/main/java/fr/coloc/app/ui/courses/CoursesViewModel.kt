package fr.coloc.app.ui.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class CoursesViewModel : ViewModel() {
    private val state = MutableStateFlow(CoursesUiState())
    val uiState = state.asStateFlow()

    companion object {
        val Factory = viewModelFactory {
            initializer { CoursesViewModel() }
        }
    }
}
