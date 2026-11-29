package fr.coloc.app.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.domain.usecase.LoadColocDetailUseCase
import fr.coloc.app.domain.usecase.LoadMyHomeUseCase
import fr.coloc.app.domain.usecase.RequestJoinUseCase
import fr.coloc.app.domain.usecase.SearchMapUseCase
import fr.coloc.app.domain.usecase.SearchNeighborhoodsUseCase
import fr.coloc.app.domain.usecase.SetFavoriteUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class MapViewModel(
    private val searchMap: SearchMapUseCase,
    private val loadDetail: LoadColocDetailUseCase,
    private val setFavorite: SetFavoriteUseCase,
    private val requestJoin: RequestJoinUseCase,
    private val searchNeighborhoods: SearchNeighborhoodsUseCase,
    loadMyHome: LoadMyHomeUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var area: MapArea? = null
    private var user: GeoPoint? = null
    private var detail: ColocDetail? = null
    private var searchJob: Job? = null
    private var suggestJob: Job? = null

    init {
        viewModelScope.launch {
            loadMyHome().onSuccess { home -> _uiState.update { it.copy(home = home) } }
        }
    }

    fun onAreaChanged(area: MapArea) {
        this.area = area
        search()
    }

    fun onUserMoved(position: GeoPoint) {
        user = position
    }

    fun onFilterToggled(filter: MapFilter) {
        _uiState.update { it.copy(filters = if (filter in it.filters) it.filters - filter else it.filters + filter) }
        search()
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query) }
        suggestJob?.cancel()
        if (query.trim().length < MIN_QUERY) {
            _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }
        suggestJob = viewModelScope.launch {
            delay(TYPING_DEBOUNCE_MS)
            searchNeighborhoods(query.trim()).onSuccess { hits -> _uiState.update { it.copy(suggestions = hits) } }
        }
    }

    fun onNeighborhoodSelected(neighborhood: Neighborhood) {
        suggestJob?.cancel()
        _uiState.update { it.copy(query = neighborhood.name, suggestions = emptyList()) }
    }

    fun onColocSelected(id: String) {
        detail = null
        _uiState.update { it.copy(selectedId = id, sheet = null) }
        viewModelScope.launch {
            loadDetail(id, user).fold(
                onSuccess = { show(it) },
                onFailure = { e ->
                    if (_uiState.value.selectedId == id) _uiState.update { it.copy(selectedId = null, error = e.message) }
                },
            )
        }
    }

    fun onSheetDismissed() {
        detail = null
        _uiState.update { it.copy(selectedId = null, sheet = null) }
    }

    fun onFavoriteToggled() {
        val current = detail ?: return
        show(current.copy(isFavorite = !current.isFavorite))
        viewModelScope.launch {
            setFavorite(current.id, !current.isFavorite).onFailure { e ->
                show(current)
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun onJoinRequested(message: String) {
        val current = detail ?: return
        viewModelScope.launch {
            requestJoin(current.id, message.trim()).fold(
                onSuccess = { show(current.copy(joinStatus = "pending")) },
                onFailure = { e -> _uiState.update { it.copy(error = e.message) } },
            )
        }
    }

    fun onErrorDismissed() {
        _uiState.update { it.copy(error = null) }
    }

    private fun search() {
        val area = area ?: return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            searchMap(area, _uiState.value.filters, user).fold(
                onSuccess = { results -> _uiState.update { it.copy(results = results) } },
                onFailure = { e -> _uiState.update { it.copy(error = e.message) } },
            )
        }
    }

    private fun show(coloc: ColocDetail) {
        if (_uiState.value.selectedId != coloc.id) return
        detail = coloc
        _uiState.update { it.copy(sheet = colocSheetState(coloc)) }
    }

    companion object {
        private const val MIN_QUERY = 2
        private const val TYPING_DEBOUNCE_MS = 300L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                MapViewModel(
                    app.searchMapUseCase,
                    app.loadColocDetailUseCase,
                    app.setFavoriteUseCase,
                    app.requestJoinUseCase,
                    app.searchNeighborhoodsUseCase,
                    app.loadMyHomeUseCase,
                )
            }
        }
    }
}
