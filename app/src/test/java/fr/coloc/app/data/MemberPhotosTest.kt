package fr.coloc.app.data

import fr.coloc.app.BuildConfig
import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.messageFromDto
import fr.coloc.app.data.model.shoppingArticle
import fr.coloc.app.data.remote.apiJson
import fr.coloc.app.data.remote.dto.MemberSummaryDto
import fr.coloc.app.data.repository.ExpenseRepository
import fr.coloc.app.testing.ColocMeApi
import fr.coloc.app.testing.FakeExpenseApi
import fr.coloc.app.ui.map.colocSheetState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MemberPhotosTest {
    private val remy = "https://cdn.coloc.fr/remy.jpg"

    @Test
    fun `la photo de l'auteur d'un message est gardée, chemin relatif complété`() {
        val message = messageFromDto(
            apiJson.decodeFromString(
                """{"id":"m1","type":"text","created_at":"2026-11-19T10:00:00Z","sender":{"id":"u1","first_name":"Léa","avatar_url":"/media/lea.jpg"}}""",
            ),
        )
        assertEquals(BuildConfig.API_BASE_URL + "media/lea.jpg", message.senderPhoto)
    }

    @Test
    fun `l'article de courses porte la photo de qui l'a ajouté`() {
        val article = shoppingArticle(
            apiJson.decodeFromString(
                """{"id":"a1","product":{"name":"Riz","category":"epicerie"},"quantity":"1","unit":"pack","added_by":{"first_name":"Rémy","avatar_url":"$remy"},"status":"to_buy"}""",
            ),
        )
        assertEquals(remy, article.addedByPhoto)
    }

    @Test
    fun `les soldes des dépenses portent la photo de chaque coloc`() = runBlocking {
        val api = FakeExpenseApi().apply {
            members = listOf(
                MemberSummaryDto("u1", "Rémy", balanceCents = 560, paidCents = 5220, avatarUrl = remy),
                MemberSummaryDto("u2", "Racim", balanceCents = -560, paidCents = 0),
            )
        }
        val data = ExpenseRepository(api, ColocMeApi()).load().getOrThrow()
        assertEquals(remy, data.members.first { it.name == "Rémy" }.photo)
        assertNull(data.members.first { it.name == "Racim" }.photo)
    }

    @Test
    fun `la fiche d'une coloc sur la carte montre les photos des membres`() {
        val detail = ColocDetail(
            "c1", "Coloc des Lilas", "Paris", null, null, null, 2, 1, null,
            memberNames = listOf("Clara", "Malik"), memberPhotos = listOf(null, remy),
        )
        assertEquals(listOf(null, remy), colocSheetState(detail).photos)
    }
}
