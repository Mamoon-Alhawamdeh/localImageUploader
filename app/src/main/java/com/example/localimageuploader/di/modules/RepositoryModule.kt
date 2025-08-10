package com.example.localimageuploader.di.modules

import com.example.localimageuploader.data.repositories.UploadRepositoryImpl
import com.example.localimageuploader.domain.repositories.UploadRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt module for binding repository implementations to their interfaces.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    /**
     * Bind UploadRepositoryImpl to UploadRepository interface
     */
    @Binds
    abstract fun bindUploadRepository(
        uploadRepositoryImpl: UploadRepositoryImpl
    ): UploadRepository
} 