package com.zj.aiproject.domain.usecase

import com.zj.aiproject.domain.repository.ItemRepository

/**
 * 从远端同步指定分类的条目并缓存到本地。
 */
class GetItemsByCategoryUseCase(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(category: String) =
        repository.getItemsByCategory(category)
}
