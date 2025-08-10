package com.example.localimageuploader.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.localimageuploader.data.local.database.converters.UploadStatusConverter
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus

/**
 * Room entity for upload items.
 * 
 * Represents an upload item in the local database with:
 * - Unique ID for database operations
 * - File information (name, path, size)
 * - Upload status and progress
 * - Download URL after successful upload
 * - Timestamps for tracking
 */
@Entity(tableName = "upload_items")
@TypeConverters(UploadStatusConverter::class)
data class UploadItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
    val status: UploadStatus,
    val downloadUrl: String? = null,
    val uploadProgress: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    
    /**
     * Convert to domain entity
     */
    fun toDomain(): UploadItem {
        return UploadItem(
            id = id,
            fileName = fileName,
            filePath = filePath,
            fileSize = fileSize,
            status = status,
            downloadUrl = downloadUrl,
            uploadProgress = uploadProgress,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
    
    /**
     * Convert from domain entity
     */
    companion object {
        fun fromDomain(uploadItem: UploadItem): UploadItemEntity {
            return UploadItemEntity(
                id = uploadItem.id,
                fileName = uploadItem.fileName,
                filePath = uploadItem.filePath,
                fileSize = uploadItem.fileSize,
                status = uploadItem.status,
                downloadUrl = uploadItem.downloadUrl,
                uploadProgress = uploadItem.uploadProgress,
                createdAt = uploadItem.createdAt,
                updatedAt = uploadItem.updatedAt
            )
        }
    }
} 