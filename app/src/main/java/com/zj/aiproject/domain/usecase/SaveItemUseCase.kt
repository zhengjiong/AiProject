package com.zj.aiproject.domain.usecase

import com.zj.aiproject.domain.model.Item
import com.zj.aiproject.domain.repository.ItemRepository

/**
 * 保存条目到本地。
 */
class SaveItemUseCase(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(item: Item) = repository.saveItem(item)
}
