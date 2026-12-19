package com.bydmate.app.emulator

import com.bydmate.app.data.vehicle.WriteAllowlist
import com.bydmate.app.data.vehicle.WriteAllowlist.Companion.BODYWORK_DEV
import com.bydmate.app.data.vehicle.WriteAllowlist.Companion.DOORS_LOCK_ALT_FID
import com.bydmate.app.emulator.EmulatorCarModel.CommandResult
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The drift guard between the app and the virtual car. The emulator does not keep its own copy
 * of the app's command map: it holds the rule «command address → field». This test loads the
 * real production allowlist and requires every address the app can write to be known to the
 * model — a command added upstream that the emulator misses fails here, by name.
 */
@RunWith(RobolectricTestRunner::class)
class EmulatorCoversAppCommandsTest {

    private val allowlist: WriteAllowlist by lazy {
        val root = generateSequence(File(".").canonicalFile) { it.parentFile }
            .firstOrNull { File(it, "app/src/main/assets/competitor-actions.json").exists() }
            ?: error("Cannot find app/src/main/assets/competitor-actions.json from ${File(".").canonicalPath}")
        WriteAllowlist.loadProduction { File(root, "app/src/main/assets/competitor-actions.json").readText() }
    }

    /** Every write the app can issue: (dev, fid, raw word, what it is). */
    private fun appWrites(): List<Triple<Pair<Int, Int>, Int, String>> = buildList {
        for (entry in allowlist.entries) {
            val address = entry.dev to entry.writeFid
            if (entry.valueMin == entry.valueMax) {
                add(Triple(address, entry.valueMin, entry.actionName))
            } else {
                // a range command: the app picks any word in it; both ends must be heard
                add(Triple(address, entry.valueMin, entry.actionName))
                add(Triple(address, entry.valueMax, entry.actionName))
            }
            // the stock «no request» reset a percent window fid takes after a target write
            WriteAllowlist.percentResetFor(entry)?.let { add(Triple(address, it.valueMin, it.actionName)) }
        }
        // the catalog-confirmed alternate of the door lock (#531)
        add(Triple(BODYWORK_DEV to DOORS_LOCK_ALT_FID, 1, "doors_unlock (alternate fid)"))
        add(Triple(BODYWORK_DEV to DOORS_LOCK_ALT_FID, 2, "doors_lock (alternate fid)"))
    }

    @Test
    fun `every address the app can write is known to the emulator`() {
        val unknown = appWrites().filter { (address, raw, _) ->
            EmulatorCarModel().applyWrite(address.first, address.second, raw) == CommandResult.UNKNOWN_FIELD
        }.map { "${it.first.first}/${it.first.second} raw=${it.second} (${it.third})" }
        assertTrue(
            "the app can write these, the emulator answers UNKNOWN_FIELD — add the rule " +
                "to EmulatorCarModel.COMMAND_WRITES: $unknown",
            unknown.isEmpty(),
        )
    }

    /**
     * The app's OWN commands (live-validated and native entries, not the competitor list) must
     * be heard as a real action or a no-op. Competitor values are held to the address test only:
     * some of them the app never sends (window half/vent go by the percent path), and others the
     * emulator refuses on purpose, as the real car does.
     */
    @Test
    fun `every command of the app itself lands as a real action or a no-op`() {
        val refused = appWrites().filter { (address, raw, name) ->
            val entry = allowlist.find(name.substringBefore(" (").lowercase())
            val own = entry != null && !entry.source.startsWith("competitor") &&
                entry.valueMin == entry.valueMax && entry.valueMin == raw
            own && EmulatorCarModel().applyWrite(address.first, address.second, raw) ==
                CommandResult.REFUSED
        }.map { "${it.first.first}/${it.first.second} raw=${it.second} (${it.third})" }
        assertTrue(
            "the app's own command values are refused by the emulator — the rule disagrees " +
                "with the allowlist: $refused",
            refused.isEmpty(),
        )
    }

    @Test
    fun `the guard sees the real command map, not an empty one`() {
        assertTrue("allowlist too small: ${allowlist.size}", allowlist.size > 100)
        assertTrue(appWrites().size > 150)
    }
}
