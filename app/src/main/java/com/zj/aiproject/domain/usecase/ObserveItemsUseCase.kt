package com.zj.aiproject.domain.usecase

import com.zj.aiproject.domain.model.Item
import com.zj.aiproject.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow

/**
 * 观察全部条目流——基于 Flow 的 UseCase，调用点简洁：
 * observeItems() 即可获取响应式数据流。
 */
class ObserveItemsUseCase(
    private val repository: ItemRepository
) {
    operator fun invoke(): Flow<List<Item>> = repository.observeItems()
}
