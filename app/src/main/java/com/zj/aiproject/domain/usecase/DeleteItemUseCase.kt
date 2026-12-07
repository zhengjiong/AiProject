package com.zj.aiproject.domain.usecase

import com.zj.aiproject.domain.repository.ItemRepository

/**
 * 删除指定条目。
 */
class DeleteItemUseCase(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteItem(id)
}
