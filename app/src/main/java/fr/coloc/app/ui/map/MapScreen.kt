package fr.coloc.app.ui.map

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import fr.coloc.app.R
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapCluster
import fr.coloc.app.data.model.MapColoc
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun MapScreen(onBack: () -> Unit, viewModel: MapViewModel = viewModel(factory = MapViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var locateRequests by rememberSaveable { mutableIntStateOf(0) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) locateRequests++
    }
    MapContent(
        state = state,
        locateRequests = locateRequests,
        onBack = onBack,
        onLocate = {
            permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        },
        onAreaChanged = viewModel::onAreaChanged,
        onUserMoved = viewModel::onUserMoved,
        onFilterToggled = viewModel::onFilterToggled,
        onQueryChanged = viewModel::onQueryChanged,
        onNeighborhoodSelected = viewModel::onNeighborhoodSelected,
        onColocSelected = viewModel::onColocSelected,
        onSheetDismissed = viewModel::onSheetDismissed,
        onFavoriteToggled = viewModel::onFavoriteToggled,
        onJoinRequested = viewModel::onJoinRequested,
        onErrorDismissed = viewModel::onErrorDismissed,
    )
}

@Composable
private fun MapContent(
    state: MapUiState,
    locateRequests: Int,
    onBack: () -> Unit,
    onLocate: () -> Unit,
    onAreaChanged: (MapArea) -> Unit,
    onUserMoved: (GeoPoint) -> Unit,
    onFilterToggled: (MapFilter) -> Unit,
    onQueryChanged: (String) -> Unit,
    onNeighborhoodSelected: (Neighborhood) -> Unit,
    onColocSelected: (String) -> Unit,
    onSheetDismissed: () -> Unit,
    onFavoriteToggled: () -> Unit,
    onJoinRequested: (String) -> Unit,
    onErrorDismissed: () -> Unit,
) {
    val viewport = rememberMapViewportState {
        setCameraOptions {
            center(MapTheme.defaultCenter.toPoint())
            zoom(MapTheme.DEFAULT_ZOOM)
        }
    }
    val focus = LocalFocusManager.current
    var filtersShown by rememberSaveable { mutableStateOf(true) }
    var writing by rememberSaveable { mutableStateOf(false) }
    val flyTo: (GeoPoint) -> Unit = { target ->
        viewport.flyTo(cameraOptions {
            center(target.toPoint())
            zoom(MapTheme.FOCUS_ZOOM)
        })
    }

    LaunchedEffect(state.home) { state.home?.let(flyTo) }
    LaunchedEffect(locateRequests) { if (locateRequests > 0) viewport.transitionToFollowPuckState() }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        ColocMap(
            viewport = viewport,
            results = state.results,
            home = state.home,
            selectedId = state.selectedId,
            showUserLocation = locateRequests > 0,
            onAreaChanged = onAreaChanged,
            onUserMoved = onUserMoved,
            onColocClick = onColocSelected,
            onMapClick = {
                focus.clearFocus()
                onSheetDismissed()
            },
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MapSearchBar(
                query = state.query,
                suggestions = state.suggestions,
                filtersShown = filtersShown,
                onBack = onBack,
                onQueryChanged = onQueryChanged,
                onSuggestion = { hit ->
                    focus.clearFocus()
                    flyTo(hit.center)
                    onNeighborhoodSelected(hit)
                },
                onFilters = { filtersShown = !filtersShown },
            )
            if (filtersShown) MapFilterChips(state.filters, onFilterToggled)
            state.error?.let { message ->
                Label(
                    message, 14, 600, colors.warning,
                    Modifier.background(colors.warningBg, RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button, onClickLabel = "Fermer", onClick = onErrorDismissed)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            MapRoundButton(
                R.drawable.fig_locate, "Me localiser", onLocate,
                Modifier.align(Alignment.End).padding(end = 16.dp, bottom = 16.dp)
                    .then(if (state.selectedId == null) Modifier.navigationBarsPadding() else Modifier),
            )
            if (state.selectedId != null) ColocSheet(state.sheet, onFavoriteToggled, onJoin = { writing = true })
        }
    }

    val sheet = state.sheet
    if (writing && sheet != null) {
        JoinRequestDialog(
            sheet.title,
            onDismiss = { writing = false },
            onSend = { message ->
                writing = false
                onJoinRequested(message)
            },
        )
    }
}

private val demoResults = MapResults(
    colocs = listOf(
        MapColoc("voltaire", "Coloc Voltaire", GeoPoint(48.86, 2.37), 4, 0),
        MapColoc("lilas", "Coloc des Lilas", GeoPoint(48.87, 2.38), 5, 1),
    ),
    clusters = listOf(MapCluster(GeoPoint(48.85, 2.36), 8)),
)

@PagePreviews
@Composable
private fun MapPreview() = ColocTheme {
    MapContent(
        MapUiState(results = demoResults, filters = setOf(MapFilter.ROOMS_AVAILABLE), selectedId = "lilas", sheet = demoSheet),
        0, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
    )
}

@PagePreviews
@Composable
private fun MapSearchPreview() = ColocTheme {
    MapContent(
        MapUiState(query = "Bell", suggestions = listOf(Neighborhood("Belleville", "Paris 20e", GeoPoint(48.87, 2.38)))),
        0, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
    )
}

@PagePreviews
@Composable
private fun MapErrorPreview() = ColocTheme {
    MapContent(
        MapUiState(error = "Connexion impossible. Vérifiez votre réseau."),
        0, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
    )
}
