package com.bydmate.app.emulation

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.bydmate.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The tablet build: the emulator, its web server, its strings and its panel page are all in. */
@RunWith(RobolectricTestRunner::class)
class EmulatorBuildIncludesEmulatorTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `flavor is emulator`() {
        assertEquals("emulator", BuildConfig.FLAVOR)
    }

    @Test
    fun `every emulator class and the web server are on the classpath`() {
        val absent = (EmulatorCutContract.classes + EmulatorCutContract.WEB_SERVER)
            .filterNot(EmulatorCutContract::isOnClasspath)
        assertTrue("must be present in the emulator build: $absent", absent.isEmpty())
    }

    @Test
    fun `every emulator string resolves`() {
        val absent = EmulatorCutContract.strings.filter {
            context.resources.getIdentifier(it, "string", context.packageName) == 0
        }
        assertTrue("must be present in the emulator build: $absent", absent.isEmpty())
    }

    @Test
    fun `the panel page is in the assets`() {
        val page = context.assets.open(EmulatorCutContract.PANEL_PAGE).bufferedReader().use { it.readText() }
        assertTrue("not the panel page", page.contains("Пульт эмулятора"))
    }
}
