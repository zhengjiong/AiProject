package com.zj.aiproject.di

import com.zj.aiproject.domain.repository.ItemRepository
import com.zj.aiproject.domain.usecase.DeleteItemUseCase
import com.zj.aiproject.domain.usecase.GetItemsByCategoryUseCase
import com.zj.aiproject.domain.usecase.ObserveItemsUseCase
import com.zj.aiproject.domain.usecase.SaveItemUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * 领域层 UseCase 模块——对应 skill 中 Koin 的 domainModule。
 * 在 di 层集中装配，保持 domain 层纯 Kotlin、不依赖任何框架。
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideObserveItemsUseCase(repository: ItemRepository): ObserveItemsUseCase =
        ObserveItemsUseCase(repository)

    @Provides
    fun provideGetItemsByCategoryUseCase(repository: ItemRepository): GetItemsByCategoryUseCase =
        GetItemsByCategoryUseCase(repository)

    @Provides
    fun provideSaveItemUseCase(repository: ItemRepository): SaveItemUseCase =
        SaveItemUseCase(repository)

    @Provides
    fun provideDeleteItemUseCase(repository: ItemRepository): DeleteItemUseCase =
        DeleteItemUseCase(repository)
}
