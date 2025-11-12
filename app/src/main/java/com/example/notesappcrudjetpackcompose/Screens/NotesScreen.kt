package com.example.notesappcrudjetpackcompose.Screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
import com.google.firebase.firestore.toObjects


@Composable
fun NotesScreen(navHostController: NavHostController) {
    val db = FirebaseFirestore.getInstance()
    // FIX 1: Renamed 'notes' to 'notesCollection' to avoid conflict and improve clarity.
    val notesCollection = db.collection("notes")

    // FIX 2: The 'remember' block should only initialize the list.
    // The 'LaunchedEffect' was moved out of the 'remember' block.
    val notesList = remember {
        mutableStateListOf<Notes>()
    }

    // FIX 3: 'LaunchedEffect' must be called directly within a Composable's scope, not inside 'remember'.
    // It's used here to listen for real-time updates from Firestore.
    LaunchedEffect(Unit) {
        // FIX 4: Use the correct variable 'notesCollection' to add the snapshot listener.
        val listener = notesCollection.addSnapshotListener { value, error ->
            // Handle potential errors from Firestore.
            if (error != null) {
                Log.e("FirestoreError", "Listen failed.", error)
                return@addSnapshotListener
            }

            // If there's data, convert it to a list of Notes objects.
            if (value != null) {
                // FIX 5: Use the 'toObjects' extension function to map the documents.
                val data = value.toObjects<Notes>()
                // FIX 6: Clear the list before adding new data to prevent duplication.
                notesList.clear()
                // Add all the new data to the state list, which triggers a recomposition.
                notesList.addAll(data)
            }
        }
        // It's good practice to remove the listener when the composable leaves the screen.
        // onDispose {} // Note: A more advanced implementation would use produceState or a ViewModel to manage the listener lifecycle.
    }


    Scaffold(floatingActionButton = {
        FloatingActionButton(
            contentColor = Color.White,
            containerColor = Color.Red,
            shape = RoundedCornerShape(corner = CornerSize(100.dp)),
            onClick = { /*TODO*/ }) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Note")
        }
    }) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(colorBlack)
                .fillMaxSize()
        ) {

            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = "Create Notes\nCRUD & Compose", style = TextStyle(
                        color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold
                    )
                )
                LazyColumn {
                    // FIX 7: 'notesList' is now correctly referenced here.
                    items(notesList) { notes ->
                        ListItems(notes)
                    }
                }
            }
        }
    }
}


@Composable
@Preview
fun ListItemsPreview() {
    ListItems(
        notes = Notes(
            id = "lkhchls",
            title = "Note 1",
            content = "This is the content of Note 1"
        )
    )
}


@Composable
fun ListItems(notes: Notes) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)

    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.CenterStart)
            ) {
                Text(
                    text = notes.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = notes.content,
                    color = Color.White
                )
            }
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }
    }
}
