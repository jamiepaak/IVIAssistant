package com.ivi.assistant.capability

import com.ivi.assistant.capability.impl.*

object CapabilityRegistry {
    private val capabilities = mutableListOf<Capability>()

    fun register(capability: Capability) {
        capabilities.removeAll { it.name == capability.name }
        capabilities.add(capability)
    }

    fun getAll(): List<Capability> = capabilities.toList()

    fun getByName(name: String): Capability? = capabilities.find { it.name == name }

    fun getByCategory(category: CapabilityCategory): List<Capability> =
        capabilities.filter { it.category == category }

    fun registerDefaults() {
        // HVAC
        register(SetHvacTemperatureCapability())
        register(SetHvacFanSpeedCapability())
        register(ToggleHvacAcCapability())
        register(ToggleHvacSeatHeaterCapability())

        // Media
        register(PlayMusicCapability())
        register(PauseMusicCapability())
        register(NextTrackCapability())
        register(PreviousTrackCapability())
        register(SetVolumeCapability())
        register(SearchMusicCapability())

        // Navigation
        register(NavigateToCapability())
        register(SearchNearbyCapability())
        register(GetEtaCapability())
        register(CancelNavigationCapability())

        // Phone
        register(MakeCallCapability())
        register(SendMessageCapability())
        register(ReadMessagesCapability())

        // Vehicle
        register(GetVehicleStatusCapability())
        register(SetDrivingModeCapability())
        register(ToggleLightsCapability())

        // System
        register(SetBrightnessCapability())
        register(SetLanguageCapability())
        register(GetWeatherCapability())
    }
}
