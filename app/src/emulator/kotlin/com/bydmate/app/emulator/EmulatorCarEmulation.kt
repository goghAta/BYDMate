package com.bydmate.app.emulator

import android.content.Context
import androidx.compose.runtime.Composable
import com.bydmate.app.data.autoservice.AutoserviceClient
import com.bydmate.app.emulation.CarEmulation
import com.bydmate.app.ui.settings.EmulatorCard
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** What the `emulator` flavor plugs into the app's [CarEmulation] seam. */
@Singleton
class EmulatorCarEmulation @Inject constructor(
    private val installer: EmulatorInstaller,
    private val model: EmulatorCarModel,
    @ApplicationContext private val context: Context,
) : CarEmulation {

    override fun install() = installer.ensureInstalled()

    /** Null whenever emulation is off, so the app keeps its ADB-backed autoservice client. */
    override fun autoserviceClient(): AutoserviceClient? =
        if (EmulatorPrefs.shouldEngage(context)) EmulatorAutoservice(model) else null

    override val settingsCard: (@Composable () -> Unit)
        get() = { EmulatorCard() }
}
