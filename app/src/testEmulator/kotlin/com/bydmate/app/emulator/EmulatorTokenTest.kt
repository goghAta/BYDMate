package com.bydmate.app.emulator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.SecureRandom

/** The gate in front of the panel: only the URL's own `k` opens the page or the socket. */
class EmulatorTokenTest {

    private val token = "0123456789abcdef0123456789abcdef"

    @Test
    fun `generated token is 32 hex characters and never repeats`() {
        val first = EmulatorToken.generate()
        val second = EmulatorToken.generate(SecureRandom())
        assertTrue(first, Regex("[0-9a-f]{32}").matches(first))
        assertTrue(second, Regex("[0-9a-f]{32}").matches(second))
        assertNotEquals(first, second)
    }

    @Test
    fun `query carries the token`() {
        assertEquals("?k=$token", EmulatorToken.query(token))
    }

    @Test
    fun `own token opens the page and the socket`() {
        assertTrue(EmulatorToken.isAuthorized("/?k=$token", token))
        assertTrue(EmulatorToken.isAuthorized("/index.html?k=$token", token))
        assertTrue(EmulatorToken.isAuthorized("/ws?k=$token", token))
        assertTrue(EmulatorToken.isAuthorized("/ws?x=1&k=$token&y=%2F", token))
    }

    @Test
    fun `wrong, missing or partial token is refused`() {
        assertFalse(EmulatorToken.isAuthorized("/", token))
        assertFalse(EmulatorToken.isAuthorized("/?k=", token))
        assertFalse(EmulatorToken.isAuthorized("/?k=${token.dropLast(1)}", token))
        assertFalse(EmulatorToken.isAuthorized("/?k=${token}0", token))
        assertFalse(EmulatorToken.isAuthorized("/?k=${token.uppercase()}", token))
        assertFalse(EmulatorToken.isAuthorized("/?x=$token", token))
        assertFalse(EmulatorToken.isAuthorized("/?kk=$token", token))
        assertFalse(EmulatorToken.isAuthorized("/?k=$token", ""))
    }

    @Test
    fun `token elsewhere in the uri does not count`() {
        assertFalse(EmulatorToken.isAuthorized("/?k=$token#k=$token", token.substring(0, 31)))
        assertFalse(EmulatorToken.isAuthorized("/$token", token))
    }

    @Test
    fun `requestUri glues the stripped query back onto the bare path`() {
        assertEquals("/?k=$token", EmulatorToken.requestUri("/", "k=$token"))
        assertEquals("/ws", EmulatorToken.requestUri("/ws", null))
        assertEquals("/ws", EmulatorToken.requestUri("/ws", ""))
        assertEquals("/index.html?k=$token&x=1", EmulatorToken.requestUri("/index.html", "k=$token&x=1"))
    }

    @Test
    fun `path is the uri without query and fragment`() {
        assertEquals("/", EmulatorToken.path("/?k=$token"))
        assertEquals("/index.html", EmulatorToken.path("/index.html?k=$token#top"))
        assertEquals("/ws", EmulatorToken.path("/ws"))
    }
}
