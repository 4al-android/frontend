package fr.coloc.app.ui.courses

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CheckoutAmountTest {
    @Test
    fun `convertit un montant saisi en centimes`() {
        assertEquals(1250, parseCents("12,50"))
        assertEquals(1250, parseCents(" 12.5 € "))
        assertEquals(800, parseCents("8"))
    }

    @Test
    fun `refuse un montant vide, nul, négatif ou trop précis`() {
        assertNull(parseCents(""))
        assertNull(parseCents("0"))
        assertNull(parseCents("-3"))
        assertNull(parseCents("1,234"))
        assertNull(parseCents("douze"))
    }

    @Test
    fun `formate l'estimation pour pré-remplir le champ`() {
        assertEquals("4,08", formatCents(408))
        assertEquals(1250, parseCents(formatCents(1250)))
    }
}
