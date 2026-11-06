package fr.coloc.app.ui

import fr.coloc.app.ui.auth.login.loginInputError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginInputTest {
    @Test
    fun emptyFieldsAreRejected() {
        val expected = "Saisissez un e-mail et un mot de passe."
        assertEquals(expected, loginInputError("", "secret"))
        assertEquals(expected, loginInputError("remy@coloc.fr", "  "))
    }

    @Test
    fun emailWithoutAtIsRejected() {
        assertEquals("Adresse e-mail invalide.", loginInputError("remy", "secret"))
    }

    @Test
    fun validInputPasses() {
        assertNull(loginInputError("remy@coloc.fr", "secret"))
    }
}
