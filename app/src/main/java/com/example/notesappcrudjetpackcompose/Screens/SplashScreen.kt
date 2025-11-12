package com.example.notesappcrudjetpackcompose.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.notesappcrudjetpackcompose.Navigation.AppRoutes
import com.example.notesappcrudjetpackcompose.R
import com.example.notesappcrudjetpackcompose.ui.theme.colorBlack
import kotlinx.coroutines.delay

// 1. Changed from a class to a top-level function. This is the standard practice.
@Composable
fun SplashScreen(navHostController: NavHostController) {

    // 2. LaunchedEffect is placed inside the composable's scope.
    LaunchedEffect(key1 = true) { // Use a stable key like true or Unit
        delay(2500)
        // 3. Navigation logic to move to the home screen after the delay.
        navHostController.navigate(AppRoutes.NOTES_SCREEN) {
            // Pop up to the "splash" route and remove it from the back stack.
            popUpTo(AppRoutes.SPLASH) {
                inclusive = true
            }
        }
    }

    // This is the UI for the splash screen.
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(color = colorBlack),
            contentAlignment = Alignment.Center // This centers all children.
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_new),
                contentDescription = "App Logo",
                // 4. Removed the redundant .align(Alignment.Center)
                modifier = Modifier.size(150.dp)
            )
        }
    }
}

// It's good practice to have a preview that doesn't require a NavController.
@Preview
@Composable
fun SplashScreenPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorBlack),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_new),
            contentDescription = "App Logo",
            modifier = Modifier.size(150.dp)
        )
    }
}
