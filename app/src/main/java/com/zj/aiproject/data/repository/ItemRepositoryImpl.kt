package com.zj.aiproject.data.repository

import com.zj.aiproject.core.error.AppError
import com.zj.aiproject.data.db.ItemDao
import com.zj.aiproject.data.mapper.toDomain
import com.zj.aiproject.data.mapper.toEntity
import com.zj.aiproject.data.remote.ItemRemoteDataSource
import com.zj.aiproject.domain.model.Categories
import com.zj.aiproject.domain.model.Item
import com.zj.aiproject.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 仓库实现（data 层）——协调本地数据源（Room）与远程数据源（Fake 网络）。
 */
@Singleton
class ItemRepositoryImpl @Inject constructor(
    private val localDataSource: ItemDao,
    private val remoteDataSource: ItemRemoteDataSource
) : ItemRepository {

    override suspend fun getItemsByCategory(category: String): Result<List<Item>> = runCatching {
        // 远端拉取 -> 缓存到本地 -> 读取本地（单一数据来源）；远端失败则降级读本地
        try {
            val remote = remoteDataSource.fetchItems(category)
            localDataSource.upsert(remote.map { it.toEntity() })
        } catch (e: Exception) {
            throw IllegalStateException(
                AppError.Network(e.message ?: "未知网络错误").toMessage()
            )
        }
        val entities = if (category == Categories.ALL) {
            localDataSource.getAllOnce()
        } else {
            localDataSource.getByCategory(category)
        }
        entities.map { it.toDomain() }
    }

    override suspend fun saveItem(item: Item): Result<Unit> = runCatching {
        localDataSource.upsert(listOf(item.toEntity()))
    }

    override suspend fun deleteItem(id: String): Result<Unit> = runCatching {
        localDataSource.deleteById(id)
    }

    override fun observeItems(): Flow<List<Item>> =
        localDataSource.observeAll().map { entities -> entities.map { it.toDomain() } }
}
