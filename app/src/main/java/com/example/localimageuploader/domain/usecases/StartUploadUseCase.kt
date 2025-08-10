package com.example.localimageuploader.domain.usecases

import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Use case for starting upload operations.
 * 
 * This use case handles:
 * - Getting next pending upload from queue
 * - Validating upload readiness
 * - Updating upload status to UPLOADING
 * - Coordinating with network layer
 */
class StartUploadUseCase @Inject constructor(
    private val uploadRepository: UploadRepository
) {
    
    /**
     * Get the next pending upload and mark it as uploading
     * 
     * @return Result containing the upload item or null if no pending uploads
     */
    suspend fun getNextUpload(): Result<UploadItem?> {
        return try {
            android.util.Log.d("StartUploadUseCase", "Getting next upload from queue in FIFO order")
            
            // Use dedicated repository method that ensures FIFO ordering
            val nextUpload = uploadRepository.getNextPendingUpload()
            
            if (nextUpload != null) {
                android.util.Log.d("StartUploadUseCase", 
                    "Processing upload in FIFO order: ${nextUpload.fileName} (created: ${nextUpload.createdAt})")
                
                // Update status to uploading
                val uploadingItem = nextUpload.copy(
                    status = UploadStatus.UPLOADING,
                    updatedAt = System.currentTimeMillis()
                )
                val updateResult = uploadRepository.updateUpload(uploadingItem)
                
                if (updateResult.isSuccess) {
                    android.util.Log.d("StartUploadUseCase", "Successfully marked upload as UPLOADING")
                    Result.success(uploadingItem)
                } else {
                    android.util.Log.e("StartUploadUseCase", "Failed to update upload status")
                    Result.failure(updateResult.exceptionOrNull() ?: Exception("Failed to update upload"))
                }
            } else {
                android.util.Log.d("StartUploadUseCase", "No pending uploads found")
                Result.success(null)
            }
        } catch (e: Exception) {
            android.util.Log.e("StartUploadUseCase", "Error getting next upload", e)
            Result.failure(e)
        }
    }
    
    /**
     * Mark upload as completed with download URL
     */
    suspend fun completeUpload(uploadId: Long, downloadUrl: String): Result<Unit> {
        return try {
            android.util.Log.d("StartUploadUseCase", "Completing upload ID: $uploadId")
            val upload = uploadRepository.getUploadById(uploadId)
            if (upload != null) {
                android.util.Log.d("StartUploadUseCase", "Found upload: ${upload.fileName}, current status: ${upload.status}")
                val completedUpload = upload.copy(
                    status = UploadStatus.COMPLETED,
                    downloadUrl = downloadUrl,
                    uploadProgress = 100,
                    updatedAt = System.currentTimeMillis()
                )
                val updateResult = uploadRepository.updateUpload(completedUpload)
                
                if (updateResult.isSuccess) {
                    android.util.Log.d("StartUploadUseCase", "Successfully marked upload as COMPLETED: ${upload.fileName}")
                    Result.success(Unit)
                } else {
                    android.util.Log.e("StartUploadUseCase", "Failed to update upload to COMPLETED: ${upload.fileName}")
                    updateResult
                }
            } else {
                android.util.Log.e("StartUploadUseCase", "Upload not found for ID: $uploadId")
                Result.failure(Exception("Upload not found for ID: $uploadId"))
            }
        } catch (e: Exception) {
            android.util.Log.e("StartUploadUseCase", "Error completing upload ID: $uploadId", e)
            Result.failure(e)
        }
    }
    
    /**
     * Mark upload as failed with error
     */
    suspend fun failUpload(uploadId: Long, error: String): Result<Unit> {
        return try {
            android.util.Log.d("StartUploadUseCase", "Failing upload ID: $uploadId, error: $error")
            val upload = uploadRepository.getUploadById(uploadId)
            if (upload != null) {
                android.util.Log.d("StartUploadUseCase", "Found upload: ${upload.fileName}, current status: ${upload.status}")
                val failedUpload = upload.copy(
                    status = UploadStatus.FAILED,
                    updatedAt = System.currentTimeMillis()
                )
                val updateResult = uploadRepository.updateUpload(failedUpload)
                
                if (updateResult.isSuccess) {
                    android.util.Log.d("StartUploadUseCase", "Successfully marked upload as FAILED: ${upload.fileName}")
                    Result.success(Unit)
                } else {
                    android.util.Log.e("StartUploadUseCase", "Failed to update upload to FAILED: ${upload.fileName}")
                    updateResult
                }
            } else {
                android.util.Log.e("StartUploadUseCase", "Upload not found for ID: $uploadId")
                Result.failure(Exception("Upload not found for ID: $uploadId"))
            }
        } catch (e: Exception) {
            android.util.Log.e("StartUploadUseCase", "Error failing upload ID: $uploadId", e)
            Result.failure(e)
        }
    }
    
    /**
     * Update upload progress
     */
    suspend fun updateProgress(uploadId: Long, progress: Int): Result<Unit> {
        return try {
            val upload = uploadRepository.getUploadById(uploadId)
            if (upload != null) {
                val updatedUpload = upload.copy(
                    uploadProgress = progress,
                    updatedAt = System.currentTimeMillis()
                )
                uploadRepository.updateUpload(updatedUpload)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get upload by ID for status checking
     */
    suspend fun getUploadById(uploadId: Long): UploadItem? {
        return uploadRepository.getUploadById(uploadId)
    }
}