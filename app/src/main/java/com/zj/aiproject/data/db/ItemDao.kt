package com.zj.aiproject.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM items WHERE category = :category")
    suspend fun getByCategory(category: String): List<ItemEntity>

    @Upsert
    suspend fun upsert(items: List<ItemEntity>)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM items")
    suspend fun getAllOnce(): List<ItemEntity>

    @Query("SELECT * FROM items")
    fun observeAll(): Flow<List<ItemEntity>>
}
