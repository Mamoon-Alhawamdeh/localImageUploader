package com.example.localimageuploader.domain.entities

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for UploadItem entity
 */
class UploadItemTest {
    
    @Test
    fun canRetryShouldReturnTrueForFailedUploads() {
        // Given
        val failedUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.FAILED
        )
        
        // When & Then
        assertTrue(failedUpload.canRetry())
    }
    
    @Test
    fun canRetryShouldReturnTrueForCanceledUploads() {
        // Given
        val canceledUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.CANCELED
        )
        
        // When & Then
        assertTrue(canceledUpload.canRetry())
    }
    
    @Test
    fun canRetryShouldReturnFalseForPendingUploads() {
        // Given
        val pendingUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PENDING
        )
        
        // When & Then
        assertFalse(pendingUpload.canRetry())
    }
    
    @Test
    fun canRetryShouldReturnFalseForUploadingUploads() {
        // Given
        val uploadingUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.UPLOADING
        )
        
        // When & Then
        assertFalse(uploadingUpload.canRetry())
    }
    
    @Test
    fun canRetryShouldReturnFalseForCompletedUploads() {
        // Given
        val completedUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.COMPLETED
        )
        
        // When & Then
        assertFalse(completedUpload.canRetry())
    }
    
    @Test
    fun canCancelShouldReturnTrueForPendingUploads() {
        // Given
        val pendingUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PENDING
        )
        
        // When & Then
        assertTrue(pendingUpload.canCancel())
    }
    
    @Test
    fun canCancelShouldReturnTrueForUploadingUploads() {
        // Given
        val uploadingUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.UPLOADING
        )
        
        // When & Then
        assertTrue(uploadingUpload.canCancel())
    }
    
    @Test
    fun canCancelShouldReturnTrueForPausedUploads() {
        // Given
        val pausedUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PAUSED
        )
        
        // When & Then
        assertTrue(pausedUpload.canCancel())
    }
    
    @Test
    fun canCancelShouldReturnFalseForCompletedUploads() {
        // Given
        val completedUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.COMPLETED
        )
        
        // When & Then
        assertFalse(completedUpload.canCancel())
    }
    
    @Test
    fun canCancelShouldReturnFalseForFailedUploads() {
        // Given
        val failedUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.FAILED
        )
        
        // When & Then
        assertFalse(failedUpload.canCancel())
    }
    
    @Test
    fun canResumeShouldReturnTrueForPausedUploads() {
        // Given
        val pausedUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PAUSED
        )
        
        // When & Then
        assertTrue(pausedUpload.canResume())
    }
    
    @Test
    fun canResumeShouldReturnFalseForNonPausedUploads() {
        // Given
        val statuses = listOf(
            UploadStatus.PENDING,
            UploadStatus.UPLOADING,
            UploadStatus.COMPLETED,
            UploadStatus.FAILED,
            UploadStatus.CANCELED
        )
        
        statuses.forEach { status ->
            val upload = UploadItem(
                id = 1L,
                fileName = "test.jpg",
                filePath = "/path/test.jpg",
                fileSize = 1024L,
                status = status
            )
            
            // When & Then
            assertFalse("canResume should be false for $status", upload.canResume())
        }
    }
    
    @Test
    fun defaultTimestampsShouldBeSetCorrectly() {
        // Given
        val currentTime = System.currentTimeMillis()
        
        // When
        val upload = UploadItem(
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PENDING
        )
        
        // Then
        assertTrue(upload.createdAt >= currentTime)
        assertTrue(upload.updatedAt >= currentTime)
        assertEquals(upload.createdAt, upload.updatedAt)
    }
    
    @Test
    fun copyWithUpdatedTimestampShouldChangeUpdatedAt() {
        // Given
        val originalUpload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PENDING,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        
        Thread.sleep(10) // Ensure time difference
        
        // When
        val updatedUpload = originalUpload.copy(
            status = UploadStatus.UPLOADING,
            updatedAt = System.currentTimeMillis()
        )
        
        // Then
        assertEquals(originalUpload.createdAt, updatedUpload.createdAt)
        assertTrue(updatedUpload.updatedAt > originalUpload.updatedAt)
        assertEquals(UploadStatus.UPLOADING, updatedUpload.status)
    }
}