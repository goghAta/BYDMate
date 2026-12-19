package com.bydmate.app.ui.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bydmate.app.R
import com.bydmate.app.ui.components.AppAlertDialog
import com.bydmate.app.ui.components.QrCode
import com.bydmate.app.ui.theme.BydTheme


/**
 * Emulator group (the in-process car emulator): the enable toggle, the panel QR and the restart
 * ask. Hidden on vendor head units — emulation cannot engage where the BYD framework is present.
 */
@Composable
internal fun EmulatorCard() {
    // The whole group, header and card included: on a vendor head unit nothing may be drawn.
    if (com.bydmate.app.emulator.EmulatorPrefs.hasVendorFramework()) return
    val colors = BydTheme.colors
    SectionHeader(text = stringResource(R.string.settings_emulator_section))
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurfaceElevated),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val emulatorContext = LocalContext.current
            var emulatorEnabled by remember { mutableStateOf(com.bydmate.app.emulator.EmulatorPrefs.enabled(emulatorContext)) }
            var emulatorRestartAsk by remember { mutableStateOf(false) }
            SettingToggleRow(
                title = stringResource(R.string.settings_emulator_title),
                traceId = "emulator",
                description = stringResource(R.string.settings_emulator_desc),
                checked = emulatorEnabled,
                onCheckedChange = { on ->
                    emulatorEnabled = on
                    com.bydmate.app.emulator.EmulatorPrefs.setEnabled(emulatorContext, on)
                    if (on) emulatorRestartAsk = true
                },
            )
            if (emulatorEnabled) {
                SettingDivider()
                var emulatorPanelOpen by remember { mutableStateOf(false) }
                SettingActionRow(
                    title = stringResource(R.string.settings_emulator_panel_title),
                    description = stringResource(R.string.settings_emulator_panel_desc),
                    buttonLabel = stringResource(R.string.settings_emulator_panel_button),
                    onClick = { emulatorPanelOpen = true },
                    style = SettingButtonStyle.Primary,
                )
                if (emulatorPanelOpen) {
                    AppAlertDialog(
                        onDismissRequest = { emulatorPanelOpen = false },
                        containerColor = colors.cardSurface,
                        title = {
                            Text(stringResource(R.string.settings_emulator_panel_title), color = colors.textPrimary)
                        },
                        text = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                val url = remember { com.bydmate.app.emulator.EmulatorBridge.panelUrl() }
                                if (url == null) {
                                    Text(
                                        stringResource(R.string.settings_emulator_panel_no_wifi),
                                        color = colors.textSecondary, fontSize = 14.sp,
                                    )
                                } else {
                                    QrCode(text = url, modifier = Modifier.size(220.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text(url, color = colors.textSecondary, fontSize = 14.sp)
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { emulatorPanelOpen = false }) {
                                Text(stringResource(R.string.settings_backup_close), color = colors.accentGreen)
                            }
                        },
                    )
                }
            }
            if (emulatorRestartAsk) {
                AppAlertDialog(
                    onDismissRequest = { emulatorRestartAsk = false },
                    containerColor = colors.cardSurface,
                    title = {
                        Text(stringResource(R.string.settings_emulator_restart_title), color = colors.textPrimary)
                    },
                    text = {
                        Text(
                            stringResource(R.string.settings_emulator_restart_text),
                            color = colors.textSecondary, fontSize = 14.sp, lineHeight = 19.sp,
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            emulatorRestartAsk = false
                            restartApp(emulatorContext)
                        }) {
                            Text(stringResource(R.string.settings_emulator_restart_now), color = colors.accentGreen)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { emulatorRestartAsk = false }) {
                            Text(stringResource(R.string.settings_emulator_restart_later), color = colors.textSecondary)
                        }
                    },
                )
            }
        }
    }
}


/**
 * Full app restart, the ProcessPhoenix recipe: commit a launcher-task start to the system
 * first, then drop this process — Android recreates the app in a fresh process, where the
 * emulator gate and every other start-time binding are evaluated from scratch.
 */
private fun restartApp(context: Context) {
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
    if (launch != null) {
        context.startActivity(
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
    }
    android.os.Process.killProcess(android.os.Process.myPid())
    kotlin.system.exitProcess(0)
}
