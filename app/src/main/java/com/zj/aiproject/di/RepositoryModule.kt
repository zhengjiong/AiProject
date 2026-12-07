package com.zj.aiproject.di

import com.zj.aiproject.data.repository.ItemRepositoryImpl
import com.zj.aiproject.domain.repository.ItemRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 仓库绑定模块——将 domain 层接口绑定到 data 层实现（依赖倒置）。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindItemRepository(impl: ItemRepositoryImpl): ItemRepository
}
