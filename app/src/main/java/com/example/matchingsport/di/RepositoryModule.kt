package com.example.matchingsport.di

import com.example.matchingsport.data.repositories.AuthRepository
import com.example.matchingsport.data.repositories.FirebaseStorageRepository
import com.example.matchingsport.data.repositories.ProfileRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing Repository instances.
 * Repositories depend on Firebase services and DAOs from other modules.
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Singleton
    @Provides
    fun provideAuthRepository(authRepository: AuthRepository): AuthRepository {
        return authRepository
    }

    @Singleton
    @Provides
    fun provideProfileRepository(profileRepository: ProfileRepository): ProfileRepository {
        return profileRepository
    }

    @Singleton
    @Provides
    fun provideFirebaseStorageRepository(storageRepository: FirebaseStorageRepository): FirebaseStorageRepository {
        return storageRepository
    }
}


