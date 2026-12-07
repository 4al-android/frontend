package fr.coloc.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenStoreTest {
    @Test
    fun `save cree une session offline et desactive offlineOnly`() {
        val store = TokenStore()
        assertFalse(store.hasOfflineSession)
        assertFalse(store.isOfflineOnly)

        store.save(Tokens("access-1", "refresh-1"), persist = false)

        assertTrue(store.isLoggedIn)
        assertTrue(store.hasOfflineSession)
        assertFalse(store.isOfflineOnly)
        assertNotNull(store.session.value)
    }

    @Test
    fun `enterOfflineSession active offlineOnly uniquement si une session existe`() {
        val store = TokenStore()
        store.enterOfflineSession()
        assertFalse(store.isOfflineOnly)

        store.save(Tokens("access-1", "refresh-1"), persist = false)
        store.enterOfflineSession()

        assertTrue(store.isOfflineOnly)
        assertTrue(store.hasOfflineSession)
    }

    @Test
    fun `clear reinitialise la session et le mode offlineOnly`() {
        val store = TokenStore()
        store.save(Tokens("access-1", "refresh-1"), persist = false)
        store.enterOfflineSession()

        store.clear()

        assertFalse(store.isLoggedIn)
        assertFalse(store.hasOfflineSession)
        assertFalse(store.isOfflineOnly)
        assertNull(store.current)
        assertNull(store.session.value)
        assertEquals(null, store.session.value)
    }
}
