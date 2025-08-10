package com.example.localimageuploader.data.local.database.converters

import androidx.room.TypeConverter
import com.example.localimageuploader.domain.entities.UploadStatus

/**
 * Type converter for UploadStatus enum to be stored in Room database.
 * 
 * Converts between UploadStatus enum and String for database storage.
 */
class UploadStatusConverter {
    
    /**
     * Convert UploadStatus enum to String for database storage
     */
    @TypeConverter
    fun fromUploadStatus(status: UploadStatus): String {
        return when (status) {
            UploadStatus.PENDING -> "PENDING"
            UploadStatus.UPLOADING -> "UPLOADING"
            UploadStatus.PAUSED -> "PAUSED"
            UploadStatus.COMPLETED -> "COMPLETED"
            UploadStatus.FAILED -> "FAILED"
            UploadStatus.CANCELED -> "CANCELED"
        }
    }
    
    /**
     * Convert String from database to UploadStatus enum
     */
    @TypeConverter
    fun toUploadStatus(status: String): UploadStatus {
        return when (status) {
            "PENDING" -> UploadStatus.PENDING
            "UPLOADING" -> UploadStatus.UPLOADING
            "PAUSED" -> UploadStatus.PAUSED
            "COMPLETED" -> UploadStatus.COMPLETED
            "FAILED" -> UploadStatus.FAILED
            "CANCELED" -> UploadStatus.CANCELED
            else -> UploadStatus.PENDING // Default fallback
        }
    }
} 