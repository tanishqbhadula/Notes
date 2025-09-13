package com.example.notes.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.notes.Models.Notes
import com.example.notes.ui.theme.cBlack
import com.example.notes.ui.theme.cDGrey
import com.example.notes.ui.theme.cLGrey
import com.google.firebase.firestore.FirebaseFirestore

@Composable
// @Preview
fun InsertNotes(navHostController: NavHostController, id: String?) {
    val context = LocalContext.current

    val db = FirebaseFirestore.getInstance()
    val notesDBRef = db.collection("notes")

    val title = remember { mutableStateOf("") }
    val description = remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if(id != "defaultID") {
            notesDBRef.document(id.toString()).get().addOnSuccessListener {
                val singleData = it.toObject(Notes::class.java)
                title.value = singleData!!.title
                description.value = singleData.description
            }
        }
    }

    Scaffold (
        containerColor = cBlack,
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                containerColor = Color.Red,
                contentColor = Color.White,
                shape = RoundedCornerShape(corner = CornerSize(100.dp)),
                onClick = {
                    if(title.value.isEmpty() && description.value.isEmpty()) {
                        Toast.makeText(context,"Enter valid values",Toast.LENGTH_SHORT)
                            .show()
                    } else{
                        val currNoteId = if( id != "defaultID") {
                            id.toString()
                        } else {
                            notesDBRef.document().id
                        }

                        val note = Notes(
                            id = currNoteId,
                            title = title.value,
                            description = description.value
                        )
                        notesDBRef.document(currNoteId).set(note).addOnCompleteListener {
                            if(it.isSuccessful) {
                                Toast.makeText(context, "Note Inserted", Toast.LENGTH_SHORT)
                                    .show()
                                navHostController.popBackStack() // send back to home screen
                            } else {
                                Toast.makeText(context, "Something went wrong", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    }
                }
            ) {
                Icon(imageVector = Icons.Default.Done, contentDescription = "add note")
            }
        }
    ){
        innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(color = cBlack)
                .fillMaxSize()
        ) {
            Column (
                modifier = Modifier.padding(20.dp)
            ){
                Text(text = "New Note", fontSize = 32.sp, style = TextStyle(color = Color.White), fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(20.dp))

                // insert note title
                TextField(
                    textStyle = TextStyle(color = cLGrey),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = cDGrey,
                        unfocusedContainerColor = cDGrey,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(corner = CornerSize(20.dp)),
                    label = { Text(text = "Note Title", style = TextStyle(fontSize = 18.sp, color = cLGrey)) },
                    value = title.value,
                    onValueChange = {
                        title.value = it
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(15.dp))

                // insert note contents
                TextField(
                    textStyle = TextStyle(color = cLGrey),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = cDGrey,
                        unfocusedContainerColor = cDGrey,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(corner = CornerSize(20.dp)),
                    label = { Text(text = "Enter Note", style = TextStyle(fontSize = 18.sp, color = cLGrey)) },
                    value = description.value,
                    onValueChange = {
                        description.value = it
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                )
            }
        }
    }
}