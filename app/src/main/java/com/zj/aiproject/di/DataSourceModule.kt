package com.zj.aiproject.di

import com.zj.aiproject.data.remote.ItemRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 远程数据源模块——更换真实网络实现（Retrofit/Ktor）时只需改这里。
 */
@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {

    @Provides
    @Singleton
    fun provideItemRemoteDataSource(): ItemRemoteDataSource = ItemRemoteDataSource()
}
