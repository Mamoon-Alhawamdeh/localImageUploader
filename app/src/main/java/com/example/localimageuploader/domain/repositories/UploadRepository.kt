package com.example.localimageuploader.domain.repositories

import android.net.Uri
import com.example.localimageuploader.domain.entities.UploadItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for upload operations.
 * 
 * Provides methods for:
 * - Local queue management
 * - Remote file uploads
 * - Progress tracking
 * - Status updates
 * - Upload controls (cancel, pause, resume)
 */
interface UploadRepository {
    
    /**
     * Add a new upload to the queue
     * 
     * @param uploadItem The upload item to add
     * @return Result containing the upload ID or error
     */
    suspend fun addUpload(uploadItem: UploadItem): Result<Long>
    
    /**
     * Get all uploads as a Flow
     * 
     * @return Flow of upload items
     */
    suspend fun getUploads(): Flow<List<UploadItem>>
    
    /**
     * Get upload by ID
     * 
     * @param id The upload ID
     * @return Upload item or null if not found
     */
    suspend fun getUploadById(id: Long): UploadItem?
    
    /**
     * Get the next upload in the queue (FIFO order)
     * 
     * @return The oldest pending upload or null if none available
     */
    suspend fun getNextPendingUpload(): UploadItem?
    
    /**
     * Update an existing upload
     * 
     * @param uploadItem The upload item to update
     * @return Result indicating success or failure
     */
    suspend fun updateUpload(uploadItem: UploadItem): Result<Unit>
    
    /**
     * Delete an upload by ID
     * 
     * @param id The upload ID to delete
     * @return Result indicating success or failure
     */
    suspend fun deleteUpload(id: Long): Result<Unit>
    
    /**
     * Get upload statistics
     * 
     * @return UploadStats containing counts by status
     */
    suspend fun getUploadStats(): UploadStats
    
    /**
     * Upload files from URIs and add them to the queue
     * 
     * @param uris List of file URIs to upload
     * @param onProgress Progress callback for each file (fileIndex, progress)
     * @return Result containing list of upload IDs
     */
    suspend fun uploadFilesFromUris(
        uris: List<Uri>,
        onProgress: (Int, Int) -> Unit
    ): Result<List<Long>>
    
    /**
     * Cancel an upload by ID
     * 
     * @param uploadId ID of the upload to cancel
     * @return Result indicating success or failure
     */
    suspend fun cancelUpload(uploadId: Long): Result<Unit>
    
    /**
     * Pause all uploads
     * 
     * @return Result indicating success or failure
     */
    suspend fun pauseAllUploads(): Result<Unit>
    
    /**
     * Resume all pending uploads
     * 
     * @return Result indicating success or failure
     */
    suspend fun resumeAllUploads(): Result<Unit>
    

}

/**
 * Statistics for upload operations
 */
data class UploadStats(
    val total: Int,
    val pending: Int,
    val uploading: Int,
    val paused: Int,
    val completed: Int,
    val failed: Int,
    val canceled: Int
) 