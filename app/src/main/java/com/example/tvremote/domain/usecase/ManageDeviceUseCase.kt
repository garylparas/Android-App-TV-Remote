package com.example.tvremote.domain.usecase

import com.example.tvremote.domain.model.DeviceConfig
import com.example.tvremote.domain.model.TvBrand
import com.example.tvremote.domain.repository.DeviceRepository
import com.example.tvremote.domain.repository.IrCodeRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ManageDeviceUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val irCodeRepository: IrCodeRepository
) {
    fun getActiveDevice(): Flow<DeviceConfig?> = deviceRepository.getActiveDevice()

    fun getAllDevices(): Flow<List<DeviceConfig>> = deviceRepository.getAllDevices()

    suspend fun addDevice(
        name: String,
        brand: TvBrand,
        codeSetId: String,
        setAsActive: Boolean = true
    ): DeviceConfig {
        val device = DeviceConfig(
            id = UUID.randomUUID().toString(),
            name = name,
            brand = brand,
            codeSetId = codeSetId,
            isActive = setAsActive
        )
        deviceRepository.addDevice(device)
        if (setAsActive) {
            deviceRepository.setActiveDevice(device.id)
        }
        return device
    }

    suspend fun deleteDevice(deviceId: String) {
        deviceRepository.deleteDevice(deviceId)
    }

    suspend fun setActiveDevice(deviceId: String) {
        deviceRepository.setActiveDevice(deviceId)
    }

    suspend fun getCodeSetsForBrand(brandId: String) = irCodeRepository.getCodeSetsForBrand(brandId)
}
