package com.example.tvremote.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val brandId: String,
    val brandName: String,
    val codeSetId: String,
    val isActive: Boolean = false
)
