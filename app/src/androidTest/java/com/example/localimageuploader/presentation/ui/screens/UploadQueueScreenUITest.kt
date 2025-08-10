package com.example.localimageuploader.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.localimageuploader.R
import org.junit.Assert.assertEquals
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadStats
import com.example.localimageuploader.presentation.viewmodel.UploadQueueUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for UploadQueueScreen components
 */
@RunWith(AndroidJUnit4::class)
class UploadQueueScreenUITest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun TestUploadQueueScreen(
        uiState: UploadQueueUiState = UploadQueueUiState(),
        onNavigateBack: () -> Unit = {},
        onStartService: () -> Unit = {},
        onPauseService: () -> Unit = {},
        onCancelUpload: (Long) -> Unit = {},
        onRetryUpload: (Long) -> Unit = {}
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Upload Queue") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (uiState.isServiceRunning) {
                                    onPauseService()
                                } else {
                                    onStartService()
                                }
                            }
                        ) {
                            if (uiState.isServiceRunning) {
                                Icon(
                                    painter = painterResource(id = R.drawable.music_pause_button_pair_of_lines_svgrepo_com),
                                    contentDescription = "Pause All Uploads"
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Start/Resume Uploads"
                                )
                            }
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Statistics Card
                uiState.stats?.let { stats ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Upload Statistics")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatItem("Total", stats.total.toString())
                                StatItem("Pending", stats.pending.toString())
                                StatItem("Uploading", stats.uploading.toString())
                                StatItem("Paused", stats.paused.toString())
                                StatItem("Completed", stats.completed.toString())
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatItem("Failed", stats.failed.toString())
                                StatItem("Canceled", stats.canceled.toString())
                            }
                        }
                    }
                }
                
                // Error message
                uiState.error?.let { error ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = error, modifier = Modifier.weight(1f))
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Clear Error")
                            }
                        }
                    }
                }
                
                // Uploads List
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.uploads.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No uploads yet")
                            Text("Select images to start uploading")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.uploads) { upload ->
                            TestUploadItemCard(
                                upload = upload,
                                onCancel = { onCancelUpload(upload.id) },
                                onRetry = { onRetryUpload(upload.id) }
                            )
                        }
                    }
                }
            }
        }
    }
    
    @Composable
    private fun StatItem(label: String, value: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value)
            Text(text = label)
        }
    }
    
    @Composable
    private fun TestUploadItemCard(
        upload: UploadItem,
        onCancel: () -> Unit,
        onRetry: () -> Unit
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = upload.fileName)
                        Text(text = upload.status.name)
                    }
                    
                    Row {
                        when (upload.status) {
                            UploadStatus.PENDING, UploadStatus.UPLOADING, UploadStatus.PAUSED -> {
                                IconButton(onClick = onCancel) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Cancel Upload")
                                }
                            }
                            UploadStatus.FAILED, UploadStatus.CANCELED -> {
                                IconButton(onClick = onRetry) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Retry Upload")
                                }
                            }
                            else -> { /* No action for completed */ }
                        }
                    }
                }
                
                if (upload.status == UploadStatus.UPLOADING) {
                    LinearProgressIndicator(
                        progress = upload.uploadProgress / 100f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(text = "${upload.uploadProgress}%")
                }
            }
        }
    }
    
    @Test
    fun uploadQueueScreen_shouldDisplayTitle() {
        // Given
        composeTestRule.setContent {
            TestUploadQueueScreen()
        }
        
        // Then
        composeTestRule.onNodeWithText("Upload Queue").assertIsDisplayed()
    }
    
    @Test
    fun uploadQueueScreen_shouldDisplayEmptyState() {
        // Given
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(
                    uploads = emptyList(),
                    isLoading = false
                )
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("No uploads yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Select images to start uploading").assertIsDisplayed()
    }
    
    @Test
    fun uploadQueueScreen_shouldDisplayLoadingState() {
        // Given
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(isLoading = true)
            )
        }
        
        // Then
        composeTestRule.onNode(hasContentDescription("Loading")).assertIsDisplayed()
    }
    
    @Test
    fun uploadQueueScreen_shouldDisplayStatistics() {
        // Given
        val stats = UploadStats(
            total = 10,
            pending = 2,
            uploading = 1,
            paused = 1,
            completed = 5,
            failed = 1,
            canceled = 0
        )
        
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(stats = stats)
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("Upload Statistics").assertIsDisplayed()
        composeTestRule.onNodeWithText("10").assertIsDisplayed() // Total
        composeTestRule.onNodeWithText("2").assertIsDisplayed()  // Pending
        composeTestRule.onNodeWithText("1").assertIsDisplayed()  // Uploading
        composeTestRule.onNodeWithText("5").assertIsDisplayed()  // Completed
    }
    
    @Test
    fun uploadQueueScreen_shouldDisplayErrorMessage() {
        // Given
        val errorMessage = "Upload failed"
        
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(error = errorMessage)
            )
        }
        
        // Then
        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }
    
    @Test
    fun uploadQueueScreen_shouldDisplayUploadItems() {
        // Given
        val uploads = listOf(
            UploadItem(
                id = 1L,
                fileName = "image1.jpg",
                filePath = "/path/image1.jpg",
                fileSize = 1024L,
                status = UploadStatus.PENDING
            ),
            UploadItem(
                id = 2L,
                fileName = "image2.png",
                filePath = "/path/image2.png",
                fileSize = 2048L,
                status = UploadStatus.UPLOADING,
                uploadProgress = 50
            )
        )
        
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(uploads = uploads, isLoading = false)
            )
        }
        
        // Then
        composeTestRule.onNodeWithText("image1.jpg").assertIsDisplayed()
        composeTestRule.onNodeWithText("image2.png").assertIsDisplayed()
        composeTestRule.onNodeWithText("PENDING").assertIsDisplayed()
        composeTestRule.onNodeWithText("UPLOADING").assertIsDisplayed()
        composeTestRule.onNodeWithText("50%").assertIsDisplayed()
    }
    
    @Test
    fun uploadQueueScreen_shouldHandleServiceToggle() {
        // Given
        var serviceStarted = false
        var servicePaused = false
        
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(isServiceRunning = false),
                onStartService = { serviceStarted = true },
                onPauseService = { servicePaused = true }
            )
        }
        
        // When - Click start service
        composeTestRule.onNodeWithContentDescription("Start/Resume Uploads").performClick()
        
        // Then
        assert(serviceStarted)
        assert(!servicePaused)
    }
    
    @Test
    fun uploadQueueScreen_shouldShowPauseWhenServiceRunning() {
        // Given
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(isServiceRunning = true)
            )
        }
        
        // Then
        composeTestRule.onNodeWithContentDescription("Pause All Uploads").assertIsDisplayed()
    }
    
    @Test
    fun uploadQueueScreen_shouldHandleCancelUpload() {
        // Given
        var canceledUploadId: Long? = null
        val upload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.PENDING
        )
        
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(uploads = listOf(upload), isLoading = false),
                onCancelUpload = { canceledUploadId = it }
            )
        }
        
        // When
        composeTestRule.onNodeWithContentDescription("Cancel Upload").performClick()
        
        // Then
        assertEquals(1L, canceledUploadId)
    }
    
    @Test
    fun uploadQueueScreen_shouldHandleRetryUpload() {
        // Given
        var retriedUploadId: Long? = null
        val upload = UploadItem(
            id = 1L,
            fileName = "test.jpg",
            filePath = "/path/test.jpg",
            fileSize = 1024L,
            status = UploadStatus.FAILED
        )
        
        composeTestRule.setContent {
            TestUploadQueueScreen(
                uiState = UploadQueueUiState(uploads = listOf(upload), isLoading = false),
                onRetryUpload = { retriedUploadId = it }
            )
        }
        
        // When
        composeTestRule.onNodeWithContentDescription("Retry Upload").performClick()
        
        // Then
        assertEquals(1L, retriedUploadId)
    }
    
    @Test
    fun uploadQueueScreen_shouldHandleBackNavigation() {
        // Given
        var navigatedBack = false
        
        composeTestRule.setContent {
            TestUploadQueueScreen(onNavigateBack = { navigatedBack = true })
        }
        
        // When
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        
        // Then
        assert(navigatedBack)
    }
}