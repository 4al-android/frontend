package fr.coloc.app.ui.map

import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.data.remote.api.MapApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.dto.ActiveColocationDto
import fr.coloc.app.data.remote.dto.ColocationLocationDto
import fr.coloc.app.data.remote.dto.GeoPointDto
import fr.coloc.app.data.remote.dto.JoinRequestInput
import fr.coloc.app.data.remote.dto.MapDetailDto
import fr.coloc.app.data.remote.dto.MapItemDto
import fr.coloc.app.data.remote.dto.MapResultDto
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.NeighborhoodHitDto
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.repository.MapRepository
import fr.coloc.app.domain.usecase.LoadColocDetailUseCase
import fr.coloc.app.domain.usecase.LoadMyHomeUseCase
import fr.coloc.app.domain.usecase.RequestJoinUseCase
import fr.coloc.app.domain.usecase.SearchMapUseCase
import fr.coloc.app.domain.usecase.SearchNeighborhoodsUseCase
import fr.coloc.app.domain.usecase.SetFavoriteUseCase
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MapViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val api = FakeMapApi()
    private val repository = MapRepository(api, object : MeApi {
        override suspend fun getMe() = MeDto(colocation = ActiveColocationDto("mine"))
        override suspend fun updateSettings(body: SettingsInput) = Unit
    })
    private val vm by lazy {
        MapViewModel(
            SearchMapUseCase(repository),
            LoadColocDetailUseCase(repository),
            SetFavoriteUseCase(repository),
            RequestJoinUseCase(repository),
            SearchNeighborhoodsUseCase(repository),
            LoadMyHomeUseCase(repository),
        )
    }
    private val paris = MapArea(2.3, 48.8, 2.4, 48.9, 13)

    @Test
    fun `ma coloc est placée sur la carte au démarrage`() {
        assertEquals(GeoPoint(48.1, 2.1), vm.uiState.value.home)
    }

    @Test
    fun `chaque déplacement de la carte recharge la zone avec les filtres`() {
        vm.onAreaChanged(paris)
        assertEquals("Coloc des Lilas", vm.uiState.value.results.colocs.single().name)

        vm.onUserMoved(GeoPoint(48.86, 2.35))
        vm.onFilterToggled(MapFilter.BUDGET)
        assertEquals(setOf(MapFilter.BUDGET), vm.uiState.value.filters)
        assertEquals(70_000, api.searches.last().rentMaxCents)
        assertEquals(48.86, api.searches.last().lat!!, 0.0)

        vm.onFilterToggled(MapFilter.BUDGET)
        assertTrue(vm.uiState.value.filters.isEmpty())
        assertNull(api.searches.last().rentMaxCents)
        assertEquals(3, api.searches.size)
    }

    @Test
    fun `sans zone connue, un filtre ne lance pas de recherche`() {
        vm.onFilterToggled(MapFilter.ROOMS_AVAILABLE)
        assertTrue(api.searches.isEmpty())
    }

    @Test
    fun `une erreur de recherche s'affiche puis se ferme`() {
        api.failure = httpError(500, message = "Serveur indisponible")
        vm.onAreaChanged(paris)
        assertEquals("Serveur indisponible", vm.uiState.value.error)
        vm.onErrorDismissed()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `choisir une coloc ouvre sa fiche, la refermer la vide`() {
        vm.onColocSelected("c1")
        assertEquals("c1", vm.uiState.value.selectedId)
        assertEquals("Coloc des Lilas", vm.uiState.value.sheet?.title)

        vm.onSheetDismissed()
        assertNull(vm.uiState.value.selectedId)
        assertNull(vm.uiState.value.sheet)
    }

    @Test
    fun `une fiche introuvable referme la sélection`() {
        api.failure = httpError(404, message = "Coloc introuvable")
        vm.onColocSelected("c1")
        assertNull(vm.uiState.value.selectedId)
        assertEquals("Coloc introuvable", vm.uiState.value.error)
    }

    @Test
    fun `favori mis à jour tout de suite puis annulé si le serveur refuse`() {
        vm.onColocSelected("c1")
        vm.onFavoriteToggled()
        assertTrue(vm.uiState.value.sheet!!.isFavorite)
        assertEquals(listOf("+c1"), api.favorites)

        api.failure = httpError(403, message = "Refusé")
        vm.onFavoriteToggled()
        assertTrue(vm.uiState.value.sheet!!.isFavorite)
        assertEquals("Refusé", vm.uiState.value.error)
    }

    @Test
    fun `la demande d'adhésion passe la fiche en attente`() {
        vm.onColocSelected("c1")
        vm.onJoinRequested("  Bonjour !  ")
        assertEquals("Bonjour !", api.joins.single().message)
        assertTrue(vm.uiState.value.sheet!!.joinPending)
    }

    @Test
    fun `une recherche trop courte vide les suggestions, un choix les ferme`() {
        vm.onQueryChanged("B")
        assertEquals("B", vm.uiState.value.query)
        assertTrue(vm.uiState.value.suggestions.isEmpty())

        vm.onNeighborhoodSelected(Neighborhood("Belleville", "Paris", GeoPoint(48.87, 2.38)))
        assertEquals("Belleville", vm.uiState.value.query)
        assertTrue(vm.uiState.value.suggestions.isEmpty())
    }
}

private class FakeMapApi : MapApi {
    data class Search(val lat: Double?, val rentMaxCents: Int?)

    var failure: Exception? = null
    val searches = mutableListOf<Search>()
    val favorites = mutableListOf<String>()
    val joins = mutableListOf<JoinRequestInput>()
    private val here = GeoPointDto(48.872, 2.387)

    private fun check() = failure?.let { throw it }

    override suspend fun search(
        bbox: String, zoom: Int, lat: Double?, lng: Double?, roomsAvailable: Boolean?,
        membersMin: Int?, membersMax: Int?, rentMaxCents: Int?,
    ): MapResultDto {
        check()
        searches += Search(lat, rentMaxCents)
        return MapResultDto(items = listOf(MapItemDto("c1", "Coloc des Lilas", "Paris", membersCount = 5, roomsAvailable = 1, publicLocation = here)))
    }

    override suspend fun detail(colocationId: String, lat: Double?, lng: Double?): MapDetailDto {
        check()
        return MapDetailDto(colocationId, "Coloc des Lilas", "Paris", membersCount = 5, maxMembers = 6, roomsAvailable = 1, publicLocation = here)
    }

    override suspend fun neighborhoods(query: String, limit: Int) = listOf(NeighborhoodHitDto("n1", "Belleville", "Paris", here))

    override suspend fun addFavorite(colocationId: String, body: JsonObject) {
        check()
        favorites += "+$colocationId"
    }

    override suspend fun removeFavorite(colocationId: String) {
        check()
        favorites += "-$colocationId"
    }

    override suspend fun requestJoin(colocationId: String, body: JoinRequestInput): JsonObject {
        check()
        joins += body
        return JsonObject(emptyMap())
    }

    override suspend fun colocation(colocationId: String) = ColocationLocationDto(location = GeoPointDto(48.1, 2.1))
}
