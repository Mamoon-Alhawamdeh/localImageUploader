package com.example.localimageuploader.domain.entities

/**
 * Domain entity representing an upload item.
 * 
 * This is the core business entity that represents an image upload
 * with all necessary information for tracking and management.
 */
data class UploadItem(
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
     * Check if the upload is in a final state (completed, failed, or canceled)
     */
    fun isFinalState(): Boolean {
        return status in listOf(UploadStatus.COMPLETED, UploadStatus.FAILED, UploadStatus.CANCELED)
    }
    
    /**
     * Check if the upload can be retried
     */
    fun canRetry(): Boolean {
        return status in listOf(UploadStatus.FAILED, UploadStatus.CANCELED)
    }
    
    /**
     * Check if the upload can be canceled
     */
    fun canCancel(): Boolean {
        return status in listOf(UploadStatus.PENDING, UploadStatus.UPLOADING, UploadStatus.PAUSED)
    }
    
    /**
     * Check if the upload can be resumed
     */
    fun canResume(): Boolean {
        return status == UploadStatus.PAUSED
    }
}

/**
 * Enum representing the status of an upload
 */
enum class UploadStatus {
    PENDING,    // Upload is queued and waiting to be processed
    UPLOADING,  // Upload is currently in progress
    PAUSED,     // Upload is paused (can be resumed)
    COMPLETED,  // Upload completed successfully
    FAILED,     // Upload failed
    CANCELED    // Upload was canceled by user
} 