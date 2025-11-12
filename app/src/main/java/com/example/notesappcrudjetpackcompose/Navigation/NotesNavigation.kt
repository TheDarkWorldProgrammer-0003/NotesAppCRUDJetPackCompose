package com.example.notesappcrudjetpackcompose.Navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.notesappcrudjetpackcompose.Screens.InsertNotesScreen
import com.example.notesappcrudjetpackcompose.Screens.NotesScreen
import com.example.notesappcrudjetpackcompose.Screens.SplashScreen

// 1. Define all your routes in a central object to prevent typos
object AppRoutes {
    const val SPLASH = "splash_screen"
    const val NOTES_SCREEN = "notes_screen"
    const val INSERT_NOTES = "insert_notes_screen"
}

@Composable
fun NotesNavigation(navController: NavHostController) {

    // 2. Use the AppRoutes object for the startDestination
    NavHost(navController = navController, startDestination = AppRoutes.SPLASH)
    {
        // 3. Use the AppRoutes object for all composable routes and navigation calls
        composable(AppRoutes.SPLASH) {
            SplashScreen(navHostController = navController) // Assuming SplashScreen handles its own navigation logic now
        }

        composable(AppRoutes.NOTES_SCREEN) {
            NotesScreen(navController)
        }

        composable(AppRoutes.INSERT_NOTES) {
            // FIX: Pass the navController directly, as expected by InsertNotesScreen
            InsertNotesScreen(navHostController = navController)
        }
    }
}
