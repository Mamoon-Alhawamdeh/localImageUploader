package com.example.localimageuploader.domain.entities

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for UploadItem business logic methods
 */
class UploadItemBusinessLogicTest {
    
    @Test
    fun canRetryShouldReturnTrueForFailedUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.FAILED)
        
        // When
        val result = upload.canRetry()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun canRetryShouldReturnTrueForCanceledUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.CANCELED)
        
        // When
        val result = upload.canRetry()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun canRetryShouldReturnFalseForCompletedUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.COMPLETED)
        
        // When
        val result = upload.canRetry()
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun canRetryShouldReturnFalseForPendingUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.PENDING)
        
        // When
        val result = upload.canRetry()
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun canCancelShouldReturnTrueForPendingUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.PENDING)
        
        // When
        val result = upload.canCancel()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun canCancelShouldReturnTrueForUploadingUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.UPLOADING)
        
        // When
        val result = upload.canCancel()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun canCancelShouldReturnTrueForPausedUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.PAUSED)
        
        // When
        val result = upload.canCancel()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun canCancelShouldReturnFalseForCompletedUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.COMPLETED)
        
        // When
        val result = upload.canCancel()
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun canResumeShouldReturnTrueForPausedUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.PAUSED)
        
        // When
        val result = upload.canResume()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun canResumeShouldReturnFalseForPendingUploads() {
        // Given
        val upload = createTestUpload(status = UploadStatus.PENDING)
        
        // When
        val result = upload.canResume()
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun uploadItemShouldHaveCorrectDefaultValues() {
        // Given
        val upload = UploadItem(
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PENDING
        )
        
        // Then
        assertEquals(0L, upload.id)
        assertEquals("test.jpg", upload.fileName)
        assertEquals("/path/test.jpg", upload.filePath)
        assertEquals(1024L, upload.fileSize)
        assertEquals(UploadStatus.PENDING, upload.status)
        assertNull(upload.downloadUrl)
        assertEquals(0, upload.uploadProgress)
        assertTrue(upload.createdAt > 0)
        assertTrue(upload.updatedAt > 0)
    }
    
    private fun createTestUpload(status: UploadStatus = UploadStatus.PENDING) = UploadItem(
        id = 1L,
        fileName = "test.jpg",
        filePath = "/path/test.jpg",
        fileSize = 1024L,
        status = status
    )
}