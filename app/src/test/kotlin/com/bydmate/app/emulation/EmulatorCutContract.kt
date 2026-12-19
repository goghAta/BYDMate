package com.bydmate.app.emulation

/**
 * What «this build carries the emulator» means. Each flavor's own test asserts its side of it:
 * the plain build must have none of it, the emulator build all of it.
 */
object EmulatorCutContract {
    val classes = listOf(
        "com.bydmate.app.emulator.EmulatorCarModel",
        "com.bydmate.app.emulator.EmulatorBridge",
        "com.bydmate.app.emulator.EmulatorInstaller",
        "com.bydmate.app.emulator.EmulatorCarEmulation",
    )

    /** The panel server library: a dependency of the emulator flavor only. */
    const val WEB_SERVER = "fi.iki.elonen.NanoHTTPD"

    val strings = listOf(
        "settings_emulator_section", "settings_emulator_title", "settings_emulator_desc",
        "settings_emulator_restart_title", "settings_emulator_restart_text",
        "settings_emulator_restart_now", "settings_emulator_restart_later",
        "settings_emulator_panel_title", "settings_emulator_panel_desc",
        "settings_emulator_panel_button", "settings_emulator_panel_no_wifi",
    )

    const val PANEL_PAGE = "emulator/index.html"

    fun isOnClasspath(className: String): Boolean = runCatching { Class.forName(className) }.isSuccess
}
