package com.example.myapplication.Room_DB

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StringItemDao {
    @Insert
    suspend fun insertAll(items: List<StringItem>)

    // ✅ Используем ПРАВИЛЬНОЕ имя таблицы: string_items
    @Query("SELECT * FROM string_items")
    fun getAll(): Flow<List<StringItem>>

    @Query("DELETE FROM string_items")
    suspend fun deleteAll(): Int
}