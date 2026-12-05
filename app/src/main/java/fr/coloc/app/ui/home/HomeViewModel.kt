package fr.coloc.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.domain.usecase.ObserveHomeUseCase
import fr.coloc.app.domain.usecase.RefreshHomeUseCase
import fr.coloc.app.domain.usecase.ToggleThanksUseCase
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class HomeViewModel(
    private val observeHome: ObserveHomeUseCase,
    private val refreshHome: RefreshHomeUseCase,
    private val toggleThanks: ToggleThanksUseCase,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(observeHome.contributions, observeHome.activity, observeHome.products) { contributions, activity, products ->
            homeUiState(observeHome.currentUser, contributions, activity, products, LocalDate.now())
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            homeUiState(
                observeHome.currentUser,
                observeHome.contributions.value,
                observeHome.activity.value,
                observeHome.products.value,
                LocalDate.now(),
            ),
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshHome()
        }
    }

    fun onThanks() {
        viewModelScope.launch {
            toggleThanks()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                HomeViewModel(app.observeHomeUseCase, app.refreshHomeUseCase, app.toggleThanksUseCase)
            }
        }
    }
}
