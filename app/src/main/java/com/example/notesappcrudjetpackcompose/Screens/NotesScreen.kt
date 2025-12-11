package com.example.notesappcrudjetpackcompose.Screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.notesappcrudjetpackcompose.Models.Notes
import com.example.notesappcrudjetpackcompose.ui.theme.colorBlack
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.toObjects

@Composable
fun NotesScreen(navHostController: NavHostController) {
    val db = FirebaseFirestore.getInstance()
    val notesCollection = db.collection("notes")

    // FIX 1: Use `mutableStateOf` for a single boolean value, not `mutableStateListOf`.
    var isLoading by remember { mutableStateOf(true) }
    val notesList = remember { mutableStateOf<List<Notes>>(emptyList()) }

    // FIX 2: Use `DisposableEffect` to manage the listener lifecycle.
    // This ensures the listener is attached when the composable enters the screen
    // and detached when it leaves, preventing memory leaks.
    DisposableEffect(Unit) {
        val listenerRegistration: ListenerRegistration = notesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("FirestoreError", "Listen failed.", error)
                isLoading = false
                return@addSnapshotListener
            }

            if (snapshot != null) {
                // Use the correct `toObjects<Notes>()` extension function.
                val data = snapshot.toObjects<Notes>()
                notesList.value = data
            }
            isLoading = false
        }

        // The `onDispose` block is called when the composable is removed from the screen.
        onDispose {
            listenerRegistration.remove()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO: Navigate to Add Note Screen */ },
                containerColor = Color.Red,
                contentColor = Color.White,
                shape = RoundedCornerShape(corner = CornerSize(100.dp))
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(colorBlack)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = "Create Notes\nCRUD & Compose",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                // FIX 3: Simplified logic. Show a progress indicator while loading,
                // otherwise show the list.
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(), // Fill the whole screen
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(50.dp) // Make it a bit bigger
                        )
                    }
                } else {
                    // FIX 4: There should only be one LazyColumn.
                    LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                        items(notesList.value) { note ->
                            ListItems(
                                notes = note,
                                onEditClick = {
                                    // TODO: Handle Edit Action
                                },
                                onDeleteClick = {
                                    // TODO: Handle Delete Action
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListItems(
    notes: Notes,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    // State to control the visibility of the dropdown menu
    var isMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(end = 40.dp) // Add padding to prevent text from overlapping with the icon
            ) {
                Text(
                    text = notes.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = notes.content,
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            // Box to wrap the icon and the dropdown menu
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More options",
                    tint = Color.White,
                    modifier = Modifier
                        .clickable { isMenuExpanded = true } // Open the menu on click
                        .padding(8.dp)
                )

                // DropdownMenu is defined here
                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false } // Close the menu
                ) {
                    DropdownMenuItem(
                        text = { Text("Update") },
                        onClick = {
                            onEditClick()
                            isMenuExpanded = false // Close menu after click
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            onDeleteClick()
                            isMenuExpanded = false // Close menu after click
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListItemsPreview() {
    ListItems(
        notes = Notes(id = "1", title = "Sample Note", content = "This is some sample content for the preview."),
        onEditClick = {},
        onDeleteClick = {}
    )
}
