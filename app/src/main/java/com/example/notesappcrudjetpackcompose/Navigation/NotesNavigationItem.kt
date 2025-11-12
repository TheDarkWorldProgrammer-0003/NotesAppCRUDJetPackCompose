package com.example.notesappcrudjetpackcompose.Navigation

sealed class NotesNavigationItem (val route: String){
    object SplashScreen : NotesNavigationItem(route = "splash")
    object InsertNotesScreen : NotesNavigationItem(route = "insert")
    object HomeScreen : NotesNavigationItem(route = "home")


}