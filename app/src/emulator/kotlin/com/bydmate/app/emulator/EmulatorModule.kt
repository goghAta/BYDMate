package com.bydmate.app.emulator

import android.content.Context
import com.bydmate.app.emulation.CarEmulation
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** The `emulator` flavor's bindings: the model and the [CarEmulation] implementation. */
@Module
@InstallIn(SingletonComponent::class)
object EmulatorModule {

    /**
     * The shared state of the emulated car; the binder, the autoservice stand-in and the push
     * pump all read and write the same instance. Provided here (not @Inject constructor) because
     * the model carries an injectable clock, so JVM tests can build their own.
     */
    @Provides
    @Singleton
    fun provideEmulatorCarModel(
        @ApplicationContext context: Context,
    ): EmulatorCarModel = EmulatorCarModel(EmulatorPrefs.loadModelState(context) ?: emptyMap())

    @Provides
    @Singleton
    fun provideCarEmulation(impl: EmulatorCarEmulation): CarEmulation = impl
}
