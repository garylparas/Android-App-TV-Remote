package com.example.tvremote.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.tvremote.data.database.dao.DeviceDao
import com.example.tvremote.data.database.entity.DeviceEntity

@Database(
    entities = [DeviceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TvRemoteDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao

    companion object {
        const val DATABASE_NAME = "tv_remote_db"
    }
}
