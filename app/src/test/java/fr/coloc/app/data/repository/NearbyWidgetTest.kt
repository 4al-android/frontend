package fr.coloc.app.data.repository

import fr.coloc.app.data.remote.api.WidgetsApi
import fr.coloc.app.data.remote.dto.NearbyWidgetDto
import fr.coloc.app.data.remote.dto.WidgetMapDetail
import fr.coloc.app.data.remote.dto.WidgetPosition
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NearbyWidgetTest {
    @Test fun missingLocationSkipsNearbyRequest() = runTest {
        val api = MapApi(WidgetMapDetail())
        assertEquals("Position indisponible.", api.nearbyCard("c").note)
        assertEquals(emptyList<WidgetPosition>(), api.positions)
    }

    @Test fun publicPositionIsPreferredAndCountsAreFormatted() = runTest {
        val public = WidgetPosition(48.8, 2.4)
        val api = MapApi(WidgetMapDetail(public, WidgetPosition(49.0, 3.0)))
        val card = api.nearbyCard("c")
        assertEquals(listOf(public), api.positions)
        assertEquals("3 colocs", card.value)
        assertEquals("1 chambre libre", card.note)
    }

    private class MapApi(val location: WidgetMapDetail) : WidgetsApi {
        val positions = mutableListOf<WidgetPosition>()
        override suspend fun mapDetail(cid: String) = location
        override suspend fun nearby(lat: Double, lng: Double): NearbyWidgetDto {
            positions += WidgetPosition(lat, lng)
            return NearbyWidgetDto(3, 1)
        }
    }
}
