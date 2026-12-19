package com.bydmate.app.emulation

import androidx.compose.runtime.Composable
import com.bydmate.app.data.autoservice.AutoserviceClient

/**
 * The seam between the app and the in-process car emulator. The emulator is a product flavor
 * (`emulator`, the tablet build): its code, panel page, strings and web server live in that
 * flavor's source set. The `plain` builds — the car, and plain development — bind [None], so
 * their APK never contains any of it.
 */
interface CarEmulation {

    /** Brings emulation up when it is switched on for this device. Runs once at app start,
     *  before anything resolves the helper binder. */
    fun install()

    /** The model-reading autoservice client while emulation is engaged, or null for the
     *  ADB-backed one. Evaluated once, at graph build. */
    fun autoserviceClient(): AutoserviceClient?

    /** The emulator's settings group, or null where there is nothing to show. */
    val settingsCard: (@Composable () -> Unit)?

    /** What the builds without the emulator get. */
    object None : CarEmulation {
        override fun install() = Unit
        override fun autoserviceClient(): AutoserviceClient? = null
        override val settingsCard: (@Composable () -> Unit)? get() = null
    }
}

/** The process-wide [CarEmulation], attached by BYDMateApp before anything else runs. */
object CarEmulationHost {
    @Volatile
    var current: CarEmulation = CarEmulation.None
        private set

    fun attach(carEmulation: CarEmulation) {
        current = carEmulation
    }
}
