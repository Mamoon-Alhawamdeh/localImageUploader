package com.example.localimageuploader.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.localimageuploader.presentation.ui.screens.HomeScreen
import com.example.localimageuploader.presentation.ui.screens.ImageSelectionScreen
import com.example.localimageuploader.presentation.ui.screens.UploadQueueScreen

/**
 * Main navigation component for the Local Image Uploader app.
 * Follows the latest Android Navigation best practices.
 *
 * @see https://developer.android.com/develop/ui/compose/navigation
 * @see https://developer.android.com/guide/navigation/use-graph/navigate
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.HOME,
        modifier = modifier
    ) {
        // Home Screen
        composable(
            route = NavRoutes.HOME
        ) {
            HomeScreen(
                onNavigateToImageSelection = {
                    navController.navigate(NavRoutes.IMAGE_SELECTION)
                },
                onNavigateToUploadQueue = {
                    navController.navigate(NavRoutes.UPLOAD_QUEUE)
                }
            )
        }
        
        // Image Selection Screen
        composable(
            route = NavRoutes.IMAGE_SELECTION
        ) {
            ImageSelectionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToUploadQueue = {
                    navController.navigate(NavRoutes.UPLOAD_QUEUE) {
                        // Clear back stack to prevent going back to image selection
                        popUpTo(NavRoutes.HOME) {
                            inclusive = false
                        }
                    }
                }
            )
        }
        
        // Upload Queue Screen
        composable(
            route = NavRoutes.UPLOAD_QUEUE
        ) {
            UploadQueueScreen(
                uploadId = null, // Temporarily set to null for simplified testing
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToUploadDetails = { id ->
                    // This navigation is not fully implemented yet, but the callback is here
                    // navController.navigate(NavRoutes.uploadQueueWithArgs(id))
                }
            )
        }
    }
} 