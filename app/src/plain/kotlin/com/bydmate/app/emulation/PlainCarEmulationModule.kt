package com.bydmate.app.emulation

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** The `plain` flavor: no emulator, so the seam resolves to [CarEmulation.None]. */
@Module
@InstallIn(SingletonComponent::class)
object PlainCarEmulationModule {

    @Provides
    @Singleton
    fun provideCarEmulation(): CarEmulation = CarEmulation.None
}
