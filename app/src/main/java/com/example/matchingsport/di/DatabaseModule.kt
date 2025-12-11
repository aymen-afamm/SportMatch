package com.example.matchingsport.di

import android.content.Context
import com.example.matchingsport.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing database and DAO instances.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Singleton
    @Provides
    fun provideUserDao(database: AppDatabase) = database.userDao()

    @Singleton
    @Provides
    fun provideMatchDao(database: AppDatabase) = database.matchDao()

    @Singleton
    @Provides
    fun provideMessageDao(database: AppDatabase) = database.messageDao()

    @Singleton
    @Provides
    fun provideUserLikeDao(database: AppDatabase) = database.userLikeDao()
}

