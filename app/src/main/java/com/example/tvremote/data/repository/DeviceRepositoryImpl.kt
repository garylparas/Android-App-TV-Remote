package com.example.tvremote.data.repository

import com.example.tvremote.data.database.dao.DeviceDao
import com.example.tvremote.data.database.entity.DeviceEntity
import com.example.tvremote.domain.model.DeviceConfig
import com.example.tvremote.domain.model.TvBrand
import com.example.tvremote.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepositoryImpl @Inject constructor(
    private val deviceDao: DeviceDao
) : DeviceRepository {

    override fun getActiveDevice(): Flow<DeviceConfig?> {
        return deviceDao.getActiveDevice().map { entity ->
            entity?.toDeviceConfig()
        }
    }

    override fun getAllDevices(): Flow<List<DeviceConfig>> {
        return deviceDao.getAllDevices().map { entities ->
            entities.map { it.toDeviceConfig() }
        }
    }

    override suspend fun addDevice(device: DeviceConfig) {
        deviceDao.insert(device.toEntity())
    }

    override suspend fun updateDevice(device: DeviceConfig) {
        deviceDao.update(device.toEntity())
    }

    override suspend fun deleteDevice(deviceId: String) {
        deviceDao.delete(deviceId)
    }

    override suspend fun setActiveDevice(deviceId: String) {
        deviceDao.clearActiveDevices()
        deviceDao.setActive(deviceId)
    }

    private fun DeviceEntity.toDeviceConfig(): DeviceConfig {
        return DeviceConfig(
            id = id,
            name = name,
            brand = TvBrand(
                id = brandId,
                name = brandName
            ),
            codeSetId = codeSetId,
            isActive = isActive
        )
    }

    private fun DeviceConfig.toEntity(): DeviceEntity {
        return DeviceEntity(
            id = id,
            name = name,
            brandId = brand.id,
            brandName = brand.name,
            codeSetId = codeSetId,
            isActive = isActive
        )
    }
}
