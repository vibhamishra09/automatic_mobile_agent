package com.example.mobileagent.memory

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ScreenDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScreen(screen: ScreenEntity)

    @Query("SELECT * FROM screens WHERE screenHash = :hash LIMIT 1")
    suspend fun getScreenByHash(hash: String): ScreenEntity?

    @Query("SELECT * FROM screens WHERE packageName = :packageName")
    suspend fun getScreensByPackage(packageName: String): List<ScreenEntity>
}