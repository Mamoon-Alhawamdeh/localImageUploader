package com.example.localimageuploader.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close

import androidx.compose.material.icons.filled.List

import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localimageuploader.R
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.presentation.viewmodel.UploadQueueUiState
import com.example.localimageuploader.presentation.viewmodel.UploadQueueViewModel

/**
 * Upload Queue Screen - Displays the list of uploads with their status.
 * Follows the latest Android Navigation best practices.
 * 
 * @param uploadId Optional upload ID for specific upload details
 * @param onNavigateBack Navigation callback to go back
 * @param onNavigateToUploadDetails Navigation callback to view upload details
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadQueueScreen(
    uploadId: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToUploadDetails: (String) -> Unit = {},
    viewModel: UploadQueueViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    
    LaunchedEffect(Unit) {
        viewModel.getUploadStats()
    }
    
    // Refresh statistics whenever the upload list changes
    LaunchedEffect(uiState.uploads) {
        viewModel.getUploadStats()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (uploadId != null) "Upload Details" else "Upload Queue"
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Single toggle button: Start Upload Service / Pause All Uploads
                    IconButton(
                        onClick = {
                            if (uiState.isServiceRunning) {
                                viewModel.pauseAllUploads()
                            } else {
                                // Check if there are paused uploads to resume, otherwise start fresh
                                if (uiState.stats?.paused ?: 0 > 0) {
                                    viewModel.resumeAllUploads()
                                } else {
                                    viewModel.startUploadService()
                                }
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
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Upload Statistics",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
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
                        Spacer(modifier = Modifier.height(8.dp))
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
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearError() }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear Error",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No uploads yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Select images to start uploading",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.uploads) { upload ->
                        UploadItemCard(
                            upload = upload,
                            onCancel = { viewModel.cancelUpload(upload.id) },
                            onRetry = { viewModel.retryUpload(upload.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun UploadItemCard(
    upload: UploadItem,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = upload.fileName,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = getStatusText(upload.status),
                        fontSize = 14.sp,
                        color = getStatusColor(upload.status)
                    )
                }
                
                // Action buttons
                Row {
                    when (upload.status) {
                        UploadStatus.PENDING, UploadStatus.UPLOADING, UploadStatus.PAUSED -> {
                            IconButton(onClick = onCancel) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Cancel Upload",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        UploadStatus.FAILED, UploadStatus.CANCELED -> {
                            IconButton(onClick = onRetry) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Retry Upload",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        else -> { /* No action for completed */ }
                    }
                }
            }
            
            // Progress indicator for uploading items
            if (upload.status == UploadStatus.UPLOADING) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = upload.uploadProgress / 100f,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${upload.uploadProgress}%",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Download URL for completed uploads
            if (upload.status == UploadStatus.COMPLETED && !upload.downloadUrl.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Download: ${upload.downloadUrl}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun getStatusText(status: UploadStatus): String {
    return when (status) {
        UploadStatus.PENDING -> "Queued"
        UploadStatus.UPLOADING -> "Uploading"
        UploadStatus.PAUSED -> "Paused"
        UploadStatus.COMPLETED -> "Completed"
        UploadStatus.FAILED -> "Failed"
        UploadStatus.CANCELED -> "Canceled"
    }
}

private fun getStatusColor(status: UploadStatus): androidx.compose.ui.graphics.Color {
    return when (status) {
        UploadStatus.PENDING -> androidx.compose.ui.graphics.Color(0xFF9E9E9E) // Gray
        UploadStatus.UPLOADING -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Blue
        UploadStatus.PAUSED -> androidx.compose.ui.graphics.Color(0xFFFF7043) // Deep Orange (distinct from canceled)
        UploadStatus.COMPLETED -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Green
        UploadStatus.FAILED -> androidx.compose.ui.graphics.Color(0xFFF44336) // Red
        UploadStatus.CANCELED -> androidx.compose.ui.graphics.Color(0xFFFF9800) // Orange
    }
} 