package com.example.mobileagent.memory

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transitions")
data class TransitionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val fromScreenHash: String,
    val toScreenHash: String,
    val action: String,
    val packageName: String,
    val timestamp: Long
)