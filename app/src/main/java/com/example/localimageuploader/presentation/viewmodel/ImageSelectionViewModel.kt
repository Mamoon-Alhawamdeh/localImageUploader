package com.example.localimageuploader.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.usecases.SelectImagesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Image Selection screen.
 * 
 * Manages:
 * - Image selection state
 * - Upload processing
 * - Error handling
 * - Success feedback
 */
@HiltViewModel
class ImageSelectionViewModel @Inject constructor(
    private val selectImagesUseCase: SelectImagesUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ImageSelectionUiState())
    val uiState: StateFlow<ImageSelectionUiState> = _uiState.asStateFlow()
    
    /**
     * Process selected images and add them to upload queue
     * 
     * @param uris List of image URIs to process
     */
    fun selectImages(uris: List<Uri>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                successMessage = null
            )
            
            val result = selectImagesUseCase(uris) { fileIndex, progress ->
                // Update progress for specific file
                updateProgress(fileIndex, progress)
            }
            
            _uiState.value = _uiState.value.copy(isLoading = false)
            
            when {
                result.isSuccess -> {
                    val uploadIds = result.getOrThrow()
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Successfully added ${uploadIds.size} images to upload queue",
                        selectedImages = emptyList() // Clear selection after successful upload
                    )
                }
                result.isFailure -> {
                    val error = result.exceptionOrNull()?.message ?: "Unknown error occurred"
                    _uiState.value = _uiState.value.copy(error = error)
                }
            }
        }
    }
    
    /**
     * Update progress for a specific file
     */
    private fun updateProgress(fileIndex: Int, progress: Int) {
        // This would update progress for specific files
        // For now, we'll just update the overall state
        _uiState.value = _uiState.value.copy(
            overallProgress = progress
        )
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}

/**
 * UI state for Image Selection screen
 */
data class ImageSelectionUiState(
    val selectedImages: List<UploadItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val overallProgress: Int = 0
) 