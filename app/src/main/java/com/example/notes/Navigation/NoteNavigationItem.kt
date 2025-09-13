package com.example.notes.Navigation

sealed class NoteNavigationItem(val route: String) {
    object SplashScreen: NoteNavigationItem(route = "splash")
    object HomeScreen: NoteNavigationItem(route = "home")
    object InsertNotesScreen: NoteNavigationItem(route = "create_notes")
}