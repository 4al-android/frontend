package fr.coloc.app.ui.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.domain.usecase.ObserveWidgetCardUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class WidgetPageViewModel(kind: WidgetKind, observeWidgetCard: ObserveWidgetCardUseCase) : ViewModel() {
    val uiState = observeWidgetCard(kind)
        .map { widgetPageUiState(kind, it) }
        .catch { emit(widgetPageUiState(kind, WidgetContent(note = "Chargement impossible."))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), widgetPageUiState(kind, WidgetContent(note = "Chargement…")))

    companion object {
        fun factory(kind: WidgetKind) = viewModelFactory {
            initializer { WidgetPageViewModel(kind, (this[APPLICATION_KEY] as ColocApplication).observeWidgetCardUseCase) }
        }
    }
}
