package com.zj.aiproject.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room 数据库实体（data 层）——不暴露给 UI，经 Mapper 转换为领域模型。
 */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val tags: String,
    val status: String,
    val category: String
)
