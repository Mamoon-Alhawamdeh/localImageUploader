package com.example.localimageuploader.data.local.dao

import androidx.room.*
import com.example.localimageuploader.data.local.entities.UploadItemEntity
import com.example.localimageuploader.domain.entities.UploadStatus
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for upload operations.
 * 
 * Provides database operations for:
 * - CRUD operations on upload items
 * - Status-based queries
 * - Statistics queries
 * - Flow-based reactive queries
 */
@Dao
interface UploadDao {
    
    /**
     * Get all uploads as a Flow
     * Ordered by createdAt ASC so newest items appear at the bottom
     */
    @Query("SELECT * FROM upload_items ORDER BY createdAt ASC")
    fun getAllUploads(): Flow<List<UploadItemEntity>>
    
    /**
     * Get upload by ID
     */
    @Query("SELECT * FROM upload_items WHERE id = :id")
    suspend fun getUploadById(id: Long): UploadItemEntity?
    
    /**
     * Get uploads by status
     */
    @Query("SELECT * FROM upload_items WHERE status = :status ORDER BY createdAt ASC")
    suspend fun getUploadsByStatus(status: UploadStatus): List<UploadItemEntity>
    
    /**
     * Insert a new upload
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpload(upload: UploadItemEntity): Long
    
    /**
     * Update an existing upload
     */
    @Update
    suspend fun updateUpload(upload: UploadItemEntity)
    
    /**
     * Delete an upload by ID
     */
    @Query("DELETE FROM upload_items WHERE id = :id")
    suspend fun deleteUpload(id: Long)
    
    /**
     * Delete all uploads
     */
    @Query("DELETE FROM upload_items")
    suspend fun deleteAllUploads()
    
    /**
     * Get total count of uploads
     */
    @Query("SELECT COUNT(*) FROM upload_items")
    suspend fun getTotalCount(): Int
    
    /**
     * Get count by status
     */
    @Query("SELECT COUNT(*) FROM upload_items WHERE status = :status")
    suspend fun getCountByStatus(status: UploadStatus): Int
    
    /**
     * Get uploads that are ready to be processed (PENDING or PAUSED status)
     */
    @Query("SELECT * FROM upload_items WHERE status IN ('PENDING', 'PAUSED') ORDER BY createdAt ASC")
    suspend fun getReadyUploads(): List<UploadItemEntity>
    
    /**
     * Get the next upload in the queue (PENDING or PAUSED)
     */
    @Query("SELECT * FROM upload_items WHERE status IN ('PENDING', 'PAUSED') ORDER BY createdAt ASC LIMIT 1")
    suspend fun getNextUpload(): UploadItemEntity?
    
    /**
     * Update upload status by ID
     */
    @Query("UPDATE upload_items SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateUploadStatus(id: Long, status: UploadStatus, updatedAt: Long = System.currentTimeMillis())
    
    /**
     * Update upload progress by ID
     */
    @Query("UPDATE upload_items SET uploadProgress = :progress, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateUploadProgress(id: Long, progress: Int, updatedAt: Long = System.currentTimeMillis())
    
    /**
     * Update upload download URL by ID
     */
    @Query("UPDATE upload_items SET downloadUrl = :downloadUrl, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateUploadDownloadUrl(id: Long, downloadUrl: String, updatedAt: Long = System.currentTimeMillis())
} 