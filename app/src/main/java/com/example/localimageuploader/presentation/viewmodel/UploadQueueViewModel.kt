package com.example.localimageuploader.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadRepository
import com.example.localimageuploader.domain.usecases.FixStuckUploadsUseCase
import com.example.localimageuploader.presentation.services.UploadServiceManager
import com.example.localimageuploader.domain.repositories.UploadStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UploadQueueViewModel @Inject constructor(
private val uploadRepository: UploadRepository,
private val uploadServiceManager: UploadServiceManager,
private val fixStuckUploadsUseCase: FixStuckUploadsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadQueueUiState())
    val uiState: StateFlow<UploadQueueUiState> = _uiState.asStateFlow()

    init {
        loadUploads()
        // Initialize service state
        _uiState.value = _uiState.value.copy(
            isServiceRunning = uploadServiceManager.isServiceRunning()
        )
    }

    /**
     * Load all uploads from the repository
     */
    private fun loadUploads() {
        viewModelScope.launch {
            uploadRepository.getUploads().collect { uploads ->
                _uiState.value = _uiState.value.copy(
                    uploads = uploads,
                    isLoading = false // Only set loading false once, never back to true
                )
            }
        }
    }

    /**
     * Cancel a specific upload
     */
    fun cancelUpload(uploadId: Long) {
        viewModelScope.launch {
            val result = uploadRepository.cancelUpload(uploadId)
            
            // Refresh statistics after cancel
            getUploadStats()
            
            // Only update error state, no loading needed for cancel
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    /**
     * Pause all uploads (stops the service)
     */
    fun pauseAllUploads() {
        viewModelScope.launch {
            // First pause any currently uploading items
            val pauseResult = uploadRepository.pauseAllUploads()
            
            // Then stop the service
            val stopResult = uploadServiceManager.stopUploadService()
            
            // Refresh statistics after pause
            getUploadStats()
            
            _uiState.value = _uiState.value.copy(
                error = if (pauseResult.isFailure || stopResult.isFailure) 
                    "Failed to pause uploads" else null,
                isServiceRunning = uploadServiceManager.isServiceRunning()
            )
        }
    }

    /**
     * Resume all uploads (converts paused to pending, then starts the service)
     */
    fun resumeAllUploads() {
        viewModelScope.launch {
            // First resume paused uploads (convert PAUSED -> PENDING)
            val resumeResult = uploadRepository.resumeAllUploads()
            
            // Then start the service to pick up pending uploads
            val startResult = uploadServiceManager.startUploadService()
            
            // Refresh statistics after resume
            getUploadStats()
            
            _uiState.value = _uiState.value.copy(
                error = if (resumeResult.isFailure || startResult.isFailure) 
                    "Failed to resume uploads" else null,
                isServiceRunning = uploadServiceManager.isServiceRunning()
            )
        }
    }

    /**
     * Retry a failed upload
     */
    fun retryUpload(uploadId: Long) {
        viewModelScope.launch {
            // Get the upload item
            val upload = uploadRepository.getUploadById(uploadId)
            if (upload != null && upload.canRetry()) {
                // Reset status to pending for retry
                val retryUpload = upload.copy(
                    status = UploadStatus.PENDING,
                    uploadProgress = 0,
                    updatedAt = System.currentTimeMillis()
                )
                
                val result = uploadRepository.updateUpload(retryUpload)
                
                // Refresh statistics after retry
                getUploadStats()
                
                // Only update error state if failed, no loading needed for retry
                if (result.isFailure) {
                    _uiState.value = _uiState.value.copy(
                        error = result.exceptionOrNull()?.message
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Upload cannot be retried"
                )
            }
        }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Get upload statistics
     */
    fun getUploadStats() {
        viewModelScope.launch {
            val stats = uploadRepository.getUploadStats()
            _uiState.value = _uiState.value.copy(stats = stats)
        }
    }

    /**
     * Start the upload service to process pending uploads
     * Following Clean Architecture: ViewModel -> ServiceManager (Presentation Layer)
     */
    fun startUploadService() {
        viewModelScope.launch {
            // First, fix any stuck uploads from previous sessions
            val fixResult = fixStuckUploadsUseCase.fixStuckUploads()
            if (fixResult.isSuccess) {
                val fixedCount = fixResult.getOrDefault(0)
                if (fixedCount > 0) {
                    android.util.Log.d("UploadQueueViewModel", "Fixed $fixedCount stuck uploads")
                }
            }
            
            val result = uploadServiceManager.startUploadService()
            
            // Refresh statistics after starting service
            getUploadStats()
            
            _uiState.value = _uiState.value.copy(
                error = if (result.isFailure) result.exceptionOrNull()?.message else null,
                isServiceRunning = uploadServiceManager.isServiceRunning()
            )
        }
    }
    
    /**
     * Stop the upload service
     */
    fun stopUploadService() {
        viewModelScope.launch {
            val result = uploadServiceManager.stopUploadService()
            
            _uiState.value = _uiState.value.copy(
                error = if (result.isFailure) result.exceptionOrNull()?.message else null,
                isServiceRunning = uploadServiceManager.isServiceRunning()
            )
        }
    }
    
    /**
     * Check if upload service is running
     */
    fun isServiceRunning(): Boolean {
        return uploadServiceManager.isServiceRunning()
    }
    
    /**
     * Refresh service running state (for auto-stop detection)
     */
    fun refreshServiceState() {
        _uiState.value = _uiState.value.copy(
            isServiceRunning = uploadServiceManager.isServiceRunning()
        )
    }
}

data class UploadQueueUiState(
    val uploads: List<UploadItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val stats: UploadStats? = null,
    val isServiceRunning: Boolean = false
) 