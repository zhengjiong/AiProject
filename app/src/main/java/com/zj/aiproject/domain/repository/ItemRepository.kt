package com.zj.aiproject.domain.repository

import com.zj.aiproject.domain.model.Item
import kotlinx.coroutines.flow.Flow

/**
 * 仓库接口（domain 层定义，data 层实现）——依赖倒置核心。
 */
interface ItemRepository {
    /** 从远端同步指定分类数据并缓存到本地，返回本地查询结果 */
    suspend fun getItemsByCategory(category: String): Result<List<Item>>

    suspend fun saveItem(item: Item): Result<Unit>

    suspend fun deleteItem(id: String): Result<Unit>

    /** 观察本地所有条目，数据变化时自动发射 */
    fun observeItems(): Flow<List<Item>>
}
