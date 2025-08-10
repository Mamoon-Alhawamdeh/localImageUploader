package com.example.localimageuploader.domain.usecases

import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Use case for processing the upload queue.
 *
 * This use case handles:
 * - Queue monitoring and management
 * - Upload prioritization
 * - Queue statistics
 * - Queue state management
 */
class ProcessUploadQueueUseCase @Inject constructor(
    private val uploadRepository: UploadRepository
) {

    /**
     * Check if there are pending uploads in the queue
     *
     * @return True if there are pending uploads
     */
    suspend fun hasPendingUploads(): Boolean {
        return try {
            val uploads = uploadRepository.getUploads().first()
            val hasPending =
                uploads.any { it.status in listOf(UploadStatus.PENDING, UploadStatus.PAUSED) }
            android.util.Log.d(
                "ProcessUploadQueueUseCase",
                "Checked ${uploads.size} uploads, found pending/paused: $hasPending"
            )
            hasPending
        } catch (e: Exception) {
            android.util.Log.e("ProcessUploadQueueUseCase", "Error checking pending uploads", e)
            false
        }
    }
}