package com.example.tvremote.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.tvremote.data.database.entity.DeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices WHERE isActive = 1 LIMIT 1")
    fun getActiveDevice(): Flow<DeviceEntity?>

    @Query("SELECT * FROM devices ORDER BY name ASC")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(device: DeviceEntity)

    @Update
    suspend fun update(device: DeviceEntity)

    @Query("DELETE FROM devices WHERE id = :deviceId")
    suspend fun delete(deviceId: String)

    @Query("UPDATE devices SET isActive = 0")
    suspend fun clearActiveDevices()

    @Query("UPDATE devices SET isActive = 1 WHERE id = :deviceId")
    suspend fun setActive(deviceId: String)
}
