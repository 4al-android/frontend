package fr.coloc.app.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class FridgeViewModel(
    private val repository: FridgeRepository,
    private val currentUser: Owner,
) : ViewModel() {
    private val controls = MutableStateFlow(FridgeControls())

    val uiState: StateFlow<FridgeUiState> = combine(repository.products, controls) { products, controls ->
        fridgeUiState(products, controls, currentUser)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        fridgeUiState(repository.products.value, controls.value, currentUser),
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                repository.load()
            } catch (_: Exception) {}
        }
    }

    fun onFilter(filter: Filter) = controls.update { it.copy(filter = filter) }

    fun onToggleSearch() = controls.update {
        it.copy(searchOpen = !it.searchOpen, query = if (it.searchOpen) "" else it.query)
    }

    fun onQuery(query: String) = controls.update { it.copy(query = query) }

    fun onToggleSort() = controls.update { it.copy(sorted = !it.sorted) }

    fun onQuantity(product: Product, quantity: Int) {
        viewModelScope.launch {
            repository.setQuantity(product.id, quantity)
        }
    }

    fun onAdd(name: String) {
        viewModelScope.launch {
            repository.add(name)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                FridgeViewModel(app.fridgeRepository, app.colocRepository.currentUser)
            }
        }
    }
}
