package com.zj.aiproject.di

import android.content.Context
import androidx.room.Room
import com.zj.aiproject.data.db.AppDatabase
import com.zj.aiproject.data.db.ItemDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 数据库模块——提供 Room 数据库与 DAO。
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "ai_project.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideItemDao(database: AppDatabase): ItemDao = database.itemDao()
}
