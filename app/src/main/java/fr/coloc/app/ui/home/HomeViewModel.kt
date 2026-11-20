package fr.coloc.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class HomeViewModel(
    private val coloc: ColocRepository,
    private val fridge: FridgeRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(coloc.contributions, coloc.activity, fridge.products) { contributions, activity, products ->
            homeUiState(coloc.currentUser, contributions, activity, products)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            homeUiState(coloc.currentUser, coloc.contributions.value, coloc.activity.value, fridge.products.value),
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                coloc.load()
            } catch (_: Exception) {}
            try {
                fridge.load()
            } catch (_: Exception) {}
        }
    }

    fun onThanks() {
        viewModelScope.launch {
            coloc.toggleThanks()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                HomeViewModel(app.colocRepository, app.fridgeRepository)
            }
        }
    }
}
