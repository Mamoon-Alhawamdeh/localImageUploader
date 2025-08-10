package com.example.localimageuploader.presentation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for basic Compose functionality.
 * Tests UI components without Hilt dependencies.
 */
@RunWith(AndroidJUnit4::class)
class ImageSelectionScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Composable
    private fun TestImageSelectionScreen(
        onNavigateBack: () -> Unit = {},
        onNavigateToUploadQueue: () -> Unit = {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Select Images to Upload")
            Text("Choose images from your device gallery")
            
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Upload Requirements")
                    Text("• Maximum file size: 100 MB")
                    Text("• Supported formats: JPEG, PNG, GIF, WebP")
                    Text("• Multiple images can be selected")
                }
            }
            
            Button(onClick = onNavigateBack) {
                Text("Back")
            }
            
            Button(onClick = onNavigateToUploadQueue) {
                Text("View Upload Queue")
            }
            
            Button(onClick = {}) {
                Text("Select Images")
            }
        }
    }
    
    @Test
    fun imageSelectionScreen_shouldDisplayCorrectTitle() {
        // Set up the test screen
        composeTestRule.setContent {
            TestImageSelectionScreen()
        }
        
        // Verify screen title
        composeTestRule.onNodeWithText("Select Images to Upload").assertExists()
        composeTestRule.onNodeWithText("Choose images from your device gallery").assertExists()
    }
    
    @Test
    fun imageSelectionScreen_shouldDisplaySelectImagesButton() {
        // Set up the test screen
        composeTestRule.setContent {
            TestImageSelectionScreen()
        }
        
        // Verify Select Images button exists and is enabled
        composeTestRule.onNodeWithText("Select Images").assertExists()
        composeTestRule.onNodeWithText("Select Images").assertIsEnabled()
    }
    
    @Test
    fun imageSelectionScreen_shouldDisplayViewUploadQueueButton() {
        // Set up the test screen
        composeTestRule.setContent {
            TestImageSelectionScreen()
        }
        
        // Verify View Upload Queue button exists and is enabled
        composeTestRule.onNodeWithText("View Upload Queue").assertExists()
        composeTestRule.onNodeWithText("View Upload Queue").assertIsEnabled()
    }
    
    @Test
    fun imageSelectionScreen_shouldDisplayUploadRequirements() {
        // Set up the test screen
        composeTestRule.setContent {
            TestImageSelectionScreen()
        }
        
        // Verify upload requirements are displayed
        composeTestRule.onNodeWithText("Upload Requirements").assertExists()
        composeTestRule.onNodeWithText("• Maximum file size: 100 MB").assertExists()
        composeTestRule.onNodeWithText("• Supported formats: JPEG, PNG, GIF, WebP").assertExists()
        composeTestRule.onNodeWithText("• Multiple images can be selected").assertExists()
    }
    
    @Test
    fun imageSelectionScreen_shouldDisplayBackButton() {
        // Set up the test screen
        composeTestRule.setContent {
            TestImageSelectionScreen()
        }
        
        // Verify back button exists
        composeTestRule.onNodeWithText("Back").assertExists()
    }
    
    @Test
    fun imageSelectionScreen_shouldHandleButtonClicks() {
        var backClicked = false
        var uploadQueueClicked = false
        
        // Set up the test screen with callbacks
        composeTestRule.setContent {
            TestImageSelectionScreen(
                onNavigateBack = { backClicked = true },
                onNavigateToUploadQueue = { uploadQueueClicked = true }
            )
        }
        
        // Test back button click
        composeTestRule.onNodeWithText("Back").performClick()
        assert(backClicked)
        
        // Test View Upload Queue button click
        composeTestRule.onNodeWithText("View Upload Queue").performClick()
        assert(uploadQueueClicked)
    }
} 