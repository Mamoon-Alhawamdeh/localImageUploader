package com.example.localimageuploader.presentation.services

import com.example.localimageuploader.domain.usecases.StartUploadUseCase
import com.example.localimageuploader.presentation.helpers.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages upload progress updates with debouncing to prevent race conditions
 * and ensure proper final status updates
 */
@Singleton
class UploadProgressManager @Inject constructor(
    private val startUploadUseCase: StartUploadUseCase,
    private val notificationHelper: NotificationHelper
) {
    
    private val progressJobs = mutableMapOf<Long, Job>()
    
    /**
     * Update progress for an upload with debouncing
     * This prevents race conditions between progress updates and completion status
     */
    fun updateProgress(
        uploadId: Long,
        fileName: String,
        progress: Int,
        scope: CoroutineScope
    ) {
        // Cancel any existing progress job for this upload
        progressJobs[uploadId]?.cancel()
        
        // Create new debounced progress update job
        progressJobs[uploadId] = scope.launch {
            try {
                // Debounce progress updates (wait 50ms for potential newer updates)
                delay(50)
                
                val progressResult = startUploadUseCase.updateProgress(uploadId, progress)
                if (progressResult.isFailure) {
                    android.util.Log.w("UploadProgressManager", 
                        "Failed to update progress for $fileName: ${progressResult.exceptionOrNull()?.message}")
                }
                
                // Show progress notification (only if this job wasn't cancelled)
                if (isActive) {
                    // Create temporary upload item for notification
                    val uploadItem = com.example.localimageuploader.domain.entities.UploadItem(
                        id = uploadId,
                        fileName = fileName,
                        filePath = "",
                        fileSize = 0,
                        uploadProgress = progress,
                        status = com.example.localimageuploader.domain.entities.UploadStatus.UPLOADING,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis(),
                        downloadUrl = null
                    )
                    notificationHelper.showUploadProgressNotification(uploadItem, progress)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("UploadProgressManager", 
                    "Error updating progress for $fileName", e)
            } finally {
                // Clean up completed job
                progressJobs.remove(uploadId)
            }
        }
    }
    
    /**
     * Cancel all pending progress updates for an upload
     * Call this before setting final status (COMPLETED/FAILED)
     */
    fun cancelProgressUpdates(uploadId: Long) {
        progressJobs[uploadId]?.cancel()
        progressJobs.remove(uploadId)
    }
    
    /**
     * Wait for all pending progress updates to complete
     * Call this before setting final status to ensure no race conditions
     */
    suspend fun waitForPendingUpdates(uploadId: Long) {
        progressJobs[uploadId]?.join()
        progressJobs.remove(uploadId)
    }
}