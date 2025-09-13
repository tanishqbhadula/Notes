package com.example.notes.Navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.notes.screens.InsertNotes
import com.example.notes.screens.MainPage
import com.example.notes.screens.SplashScreen

@Composable
fun NotesNavigation(navHostController: NavHostController) {
    NavHost(navController = navHostController, startDestination = "splash") {
        composable(NoteNavigationItem.SplashScreen.route) {
            SplashScreen(navHostController)
        }
        composable(NoteNavigationItem.HomeScreen.route) {
            MainPage(navHostController)
        }
        composable(NoteNavigationItem.InsertNotesScreen.route + "/{id}") {
            val id = it.arguments?.getString("id")
            InsertNotes(navHostController,id)
        }
    }
}