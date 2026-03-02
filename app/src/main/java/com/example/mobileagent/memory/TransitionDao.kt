package com.example.mobileagent.memory

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TransitionDao {

    @Insert
    suspend fun insertTransition(transition: TransitionEntity)

    @Query("SELECT * FROM transitions WHERE fromScreenHash = :hash")
    suspend fun getTransitionsFrom(hash: String): List<TransitionEntity>

    @Query("SELECT * FROM transitions WHERE packageName = :packageName")
    suspend fun getTransitionsByPackage(packageName: String): List<TransitionEntity>
}