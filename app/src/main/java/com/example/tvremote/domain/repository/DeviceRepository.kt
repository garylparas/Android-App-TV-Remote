package com.example.tvremote.domain.repository

import com.example.tvremote.domain.model.DeviceConfig
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun getActiveDevice(): Flow<DeviceConfig?>
    fun getAllDevices(): Flow<List<DeviceConfig>>
    suspend fun addDevice(device: DeviceConfig)
    suspend fun updateDevice(device: DeviceConfig)
    suspend fun deleteDevice(deviceId: String)
    suspend fun setActiveDevice(deviceId: String)
}
