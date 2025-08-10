package com.example.localimageuploader.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.localimageuploader.data.local.dao.UploadDao
import com.example.localimageuploader.data.local.entities.UploadItemEntity
import com.example.localimageuploader.data.local.database.converters.UploadStatusConverter

/**
 * Room database for the application.
 * This manages all database operations and provides access to DAOs.
 */
@Database(
    entities = [UploadItemEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(UploadStatusConverter::class)
abstract class AppDatabase : RoomDatabase() {
    
    /**
     * Get the upload DAO
     */
    abstract fun uploadDao(): UploadDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        /**
         * Get database instance (singleton pattern)
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "upload_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
} 