package fr.coloc.app.ui.map

import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.MapFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MapUiStateTest {
    private val lilas = ColocDetail(
        id = "c1", name = "Coloc des Lilas", city = "Paris 20e", neighborhood = "Belleville", description = " ",
        distanceMeters = 1234.0, membersCount = 5, roomsAvailable = 1, rentCents = 61950,
        memberNames = listOf("Clara", "Malik", "Jade", "Sami", "Kim"), isFavorite = false, joinStatus = "pending",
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
        assertTrue(sheet.joinPending)
    }

    @Test
    fun `la fiche sans quartier, distance ni loyer reste lisible`() {
        val sheet = colocSheetState(lilas.copy(neighborhood = null, distanceMeters = null, rentCents = null, roomsAvailable = 0, joinStatus = null))
        assertEquals("Paris 20e", sheet.subtitle)
        assertNull(sheet.rentLabel)
        assertEquals("Complet", sheet.roomsLabel)
        assertFalse(sheet.hasRooms)
        assertFalse(sheet.joinPending)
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
    fun `compteurs et filtres`() {
        assertEquals("1 coloc", membersLabel(1))
        assertEquals("3 chambres libres", roomsLabel(3))
        assertEquals("Chambre dispo", filterLabel(MapFilter.ROOMS_AVAILABLE))
        assertEquals("2 – 4 colocs", filterLabel(MapFilter.SMALL_COLOC))
        assertEquals("< 700 €", filterLabel(MapFilter.BUDGET))
    }
}
