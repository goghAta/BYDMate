package com.bydmate.app.emulation

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.bydmate.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.FileNotFoundException

/** The car build: no emulator code, no web server, no strings, no panel page. */
@RunWith(RobolectricTestRunner::class)
class PlainBuildExcludesEmulatorTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `flavor is plain`() {
        assertEquals("plain", BuildConfig.FLAVOR)
    }

    @Test
    fun `no emulator class and no web server are on the classpath`() {
        val present = (EmulatorCutContract.classes + EmulatorCutContract.WEB_SERVER)
            .filter(EmulatorCutContract::isOnClasspath)
        assertTrue("must be absent from the plain build: $present", present.isEmpty())
    }

    @Test
    fun `no emulator strings`() {
        val present = EmulatorCutContract.strings.filter {
            context.resources.getIdentifier(it, "string", context.packageName) != 0
        }
        assertTrue("must be absent from the plain build: $present", present.isEmpty())
    }

    @Test
    fun `no panel page in the assets`() {
        try {
            context.assets.open(EmulatorCutContract.PANEL_PAGE).close()
            fail("the plain build must not ship ${EmulatorCutContract.PANEL_PAGE}")
        } catch (expected: FileNotFoundException) {
            // the point of the test
        }
    }
}
