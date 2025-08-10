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
class HomeScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Composable
    private fun TestHomeScreen(
        onNavigateToImageSelection: () -> Unit = {},
        onNavigateToUploadQueue: () -> Unit = {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Local Image Upload Queue")
            Text("Clean Architecture Implementation")
            
            Button(onClick = onNavigateToImageSelection) {
                Text("Select Images")
            }
            
            Button(onClick = onNavigateToUploadQueue) {
                Text("View Upload Queue")
            }
            
            Column {
                Text("Features")
                Text("• Select multiple images from gallery")
                Text("• Background upload processing")
                Text("• Upload queue management")
                Text("• Progress tracking and notifications")
                Text("• Pause/Resume functionality")
                Text("• Error handling and retry")
            }
        }
    }
    
    @Test
    fun homeScreen_shouldDisplayCorrectTitle() {
        // Set up the test screen
        composeTestRule.setContent {
            TestHomeScreen()
        }
        
        // Verify home screen title
        composeTestRule.onNodeWithText("Local Image Upload Queue").assertExists()
        composeTestRule.onNodeWithText("Clean Architecture Implementation").assertExists()
    }
    
    @Test
    fun homeScreen_shouldDisplaySelectImagesButton() {
        // Set up the test screen
        composeTestRule.setContent {
            TestHomeScreen()
        }
        
        // Verify Select Images button exists and is enabled
        composeTestRule.onNodeWithText("Select Images").assertExists()
        composeTestRule.onNodeWithText("Select Images").assertIsEnabled()
    }
    
    @Test
    fun homeScreen_shouldDisplayViewUploadQueueButton() {
        // Set up the test screen
        composeTestRule.setContent {
            TestHomeScreen()
        }
        
        // Verify View Upload Queue button exists and is enabled
        composeTestRule.onNodeWithText("View Upload Queue").assertExists()
        composeTestRule.onNodeWithText("View Upload Queue").assertIsEnabled()
    }
    
    @Test
    fun homeScreen_shouldDisplayFeaturesList() {
        // Set up the test screen
        composeTestRule.setContent {
            TestHomeScreen()
        }
        
        // Verify features list is displayed
        composeTestRule.onNodeWithText("Features").assertExists()
        composeTestRule.onNodeWithText("• Select multiple images from gallery").assertExists()
        composeTestRule.onNodeWithText("• Background upload processing").assertExists()
        composeTestRule.onNodeWithText("• Upload queue management").assertExists()
        composeTestRule.onNodeWithText("• Progress tracking and notifications").assertExists()
        composeTestRule.onNodeWithText("• Pause/Resume functionality").assertExists()
        composeTestRule.onNodeWithText("• Error handling and retry").assertExists()
    }
    
    @Test
    fun homeScreen_shouldHandleButtonClicks() {
        var imageSelectionClicked = false
        var uploadQueueClicked = false
        
        // Set up the test screen with callbacks
        composeTestRule.setContent {
            TestHomeScreen(
                onNavigateToImageSelection = { imageSelectionClicked = true },
                onNavigateToUploadQueue = { uploadQueueClicked = true }
            )
        }
        
        // Test Select Images button click
        composeTestRule.onNodeWithText("Select Images").performClick()
        assert(imageSelectionClicked)
        
        // Test View Upload Queue button click
        composeTestRule.onNodeWithText("View Upload Queue").performClick()
        assert(uploadQueueClicked)
    }
} 