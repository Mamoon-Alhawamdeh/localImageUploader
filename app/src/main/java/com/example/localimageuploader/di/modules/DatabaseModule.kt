package com.example.localimageuploader.di.modules

import android.content.Context
import androidx.room.Room
import com.example.localimageuploader.data.local.dao.UploadDao
import com.example.localimageuploader.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing database-related dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * Provide AppDatabase instance
     */
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }
    
    /**
     * Provide UploadDao instance
     */
    @Provides
    @Singleton
    fun provideUploadDao(database: AppDatabase): UploadDao {
        return database.uploadDao()
    }
} 