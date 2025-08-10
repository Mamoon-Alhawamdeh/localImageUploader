package com.example.localimageuploader.di.modules

import android.content.Context
import com.example.localimageuploader.data.remote.api.ImgBBApi
import com.example.localimageuploader.data.remote.network.NetworkConfig
import com.example.localimageuploader.data.remote.services.UploadService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for network-related dependencies.
 * 
 * Provides:
 * - NetworkConfig for Retrofit setup
 * - ImgBBApi for file uploads
 * - UploadService for upload operations
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    /**
     * Provides NetworkConfig singleton
     */
    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig {
        return NetworkConfig()
    }
    
    /**
     * Provides ImgBBApi from NetworkConfig
     */
    @Provides
    @Singleton
    fun provideImgBBApi(networkConfig: NetworkConfig): ImgBBApi {
        return networkConfig.imgBBApi
    }

    /**
     * Provides UploadService with dependencies
     */
    @Provides
    @Singleton
    fun provideUploadService(
        imgBBApi: ImgBBApi
    ): UploadService {
        return UploadService(imgBBApi)
    }
}