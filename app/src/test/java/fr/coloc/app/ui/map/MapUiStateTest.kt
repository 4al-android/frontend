package fr.coloc.app.ui.map

import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapCluster
import fr.coloc.app.data.model.MapColoc
import fr.coloc.app.data.model.MapResults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MapUiStateTest {
    private val lilas = ColocDetail(
        id = "c1", name = "Coloc des Lilas", city = "Paris 20e", neighborhood = "Belleville", description = " ",
        distanceMeters = 1234.0, membersCount = 5, roomsAvailable = 1, rentCents = 61950,
        memberNames = listOf("Clara", "Malik", "Jade", "Sami", "Kim"),
    )

    @Test
    fun `la fiche reprend la maquette`() {
        val sheet = colocSheetState(lilas)
        assertEquals("Belleville · Paris 20e · à 1,2 km", sheet.subtitle)
        assertEquals("5 colocs", sheet.membersLabel)
        assertEquals("1 chambre libre", sheet.roomsLabel)
        assertEquals("~ 620 € / mois", sheet.rentLabel)
        assertEquals(listOf("CL", "MA", "JA", "SA"), sheet.initials)
        assertEquals("Clara, Malik, Jade et 2 autres", sheet.namesLabel)
        assertNull(sheet.description)
    }

    @Test
    fun `la fiche sans quartier, distance ni loyer reste lisible`() {
        val sheet = colocSheetState(lilas.copy(neighborhood = null, distanceMeters = null, rentCents = null, roomsAvailable = 0))
        assertEquals("Paris 20e", sheet.subtitle)
        assertNull(sheet.rentLabel)
        assertEquals("Complet", sheet.roomsLabel)
        assertFalse(sheet.hasRooms)
    }

    @Test
    fun distances() {
        assertEquals("à 350 m", distanceLabel(348.0))
        assertEquals("à 1,0 km", distanceLabel(1000.0))
        assertEquals("à 12,5 km", distanceLabel(12_480.0))
    }

    @Test
    fun prénoms() {
        assertEquals("", namesLabel(emptyList(), 0))
        assertEquals("Clara", namesLabel(listOf("Clara"), 1))
        assertEquals("Clara et Malik", namesLabel(listOf("Clara", "Malik"), 2))
        assertEquals("Clara, Malik et Jade", namesLabel(listOf("Clara", "Malik", "Jade"), 3))
        assertEquals("Clara, Malik, Jade et 1 autre", namesLabel(listOf("Clara", "Malik", "Jade", "Sami"), 4))
        assertEquals("Clara et 3 autres", namesLabel(listOf("Clara"), 4))
    }

    @Test
    fun compteurs() {
        assertEquals("1 coloc", membersLabel(1))
        assertEquals("3 chambres libres", roomsLabel(3))
    }
}

class GroupNearbyTest {
    private fun coloc(id: String, lat: Double, lng: Double) = MapColoc(id, id, GeoPoint(lat, lng), 3, 0)

    private val results = MapResults(
        colocs = listOf(coloc("a", 48.870, 2.380), coloc("b", 48.871, 2.385), coloc("loin", 48.95, 2.20)),
        clusters = listOf(MapCluster(GeoPoint(45.0, 4.0), 12)),
    )

    @Test
    fun `dézoomé, les colocs proches se réunissent`() {
        val grouped = groupNearby(results, zoom = 12)
        assertEquals(listOf("loin"), grouped.colocs.map { it.id })
        val merged = grouped.clusters.last()
        assertEquals(2, merged.count)
        assertEquals(48.8705, merged.position.latitude, 1e-9)
        assertEquals(12, grouped.clusters.first().count)
    }

    @Test
    fun `zoomé, chaque coloc garde son repère`() {
        val grouped = groupNearby(results, zoom = 16)
        assertEquals(listOf("a", "b", "loin"), grouped.colocs.map { it.id })
        assertEquals(1, grouped.clusters.size)
    }
}
