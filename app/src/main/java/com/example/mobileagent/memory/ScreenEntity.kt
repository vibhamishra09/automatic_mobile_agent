package com.example.mobileagent.memory

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "screens")
data class ScreenEntity(

    @PrimaryKey
    val screenHash: String,

    val packageName: String,

    val html: String,

    val timestamp: Long
)