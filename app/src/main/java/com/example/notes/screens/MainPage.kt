package com.example.notes.screens

import android.app.AlertDialog
import android.content.DialogInterface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavHostController
import com.example.notes.Models.Notes
import com.example.notes.Navigation.NoteNavigationItem
import com.example.notes.ui.theme.cBlack
import com.example.notes.ui.theme.cDGrey
import com.example.notes.ui.theme.cLGrey
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

@Composable
// @Preview
fun MainPage(navHostController: NavHostController){
    //val systemUiController = rememberS
    val db = FirebaseFirestore.getInstance()
    val notesDBRef = db.collection("notes")

    val notesList = remember { mutableStateListOf<Notes>() }
    val dataValue = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        notesDBRef.addSnapshotListener { value, error ->
            if(error == null) {
                val data = value?.toObjects(Notes::class.java)
                notesList.clear()
                notesList.addAll(data!!)
                dataValue.value = true
            }
            else { dataValue.value = false }
        }
    }
    Scaffold(
        containerColor = cBlack,
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                contentColor = Color.White,
                containerColor = Color.Red,
                shape = RoundedCornerShape(corner = CornerSize(100.dp)),
                onClick = {
                    navHostController.navigate(NoteNavigationItem.InsertNotesScreen.route + "/defaultID")
                }
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add New Note")
            }
        }
    ){
        innerPadding->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(color = cBlack)
                .fillMaxSize()
        ) {
            Column (
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    text = "Enter Notes",
                    style = TextStyle(fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))
                if(dataValue.value) {
                    LazyColumn {
                        items(notesList) { notes->
                            ListItems(notes, notesDBRef, navHostController)
                        }
                    }
                }
                else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator(modifier = Modifier
                            .size(25.dp)
                            .align(Alignment.Center))
                    }
                }
            }
        }
    }
}

@Composable
fun ListItems(notes: Notes, notesDBRef: CollectionReference, navHostController: NavHostController) {

    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clip(shape = RoundedCornerShape(size = 20.dp))
            .background(color = cDGrey)
    ) {

        DropdownMenu(
            shape = RoundedCornerShape(corner = CornerSize(20.dp)),
            modifier = Modifier.background(color = cDGrey),
            properties = PopupProperties(clippingEnabled = true),
            offset = DpOffset(x = (-35).dp, y = (-50).dp),
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {

            DropdownMenuItem(text = { Text( text = "Update" , style = TextStyle(color = Color.White) ) },
                onClick = {
                    navHostController.navigate(NoteNavigationItem.InsertNotesScreen.route + "/${notes.id}")
                }
            )
            DropdownMenuItem(text = { Text( text = "Delete" , style = TextStyle(color = Color.White) ) },
                onClick = {
                    val alertDialog = AlertDialog.Builder(context)
                    alertDialog.setMessage("Do you want to delete this note?")
                    alertDialog.setPositiveButton("Yes") { dialog, which ->
                        notesDBRef.document(notes.id).delete()
                        dialog?.dismiss()
                        expanded = false
                    }
                    alertDialog.setNegativeButton("No") { dialog, which ->
                        dialog?.dismiss()
                        expanded = false
                    }
                    alertDialog.show()
                }
            )
        }
        
        // 3 dots
        Icon(imageVector = Icons.Default.MoreVert,
            contentDescription = "more options",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(5.dp)
                .clickable { expanded = !expanded }
        )

        //notes
        Column (
            modifier = Modifier.padding(20.dp)
        ) {
            Text(text = notes.title, style = TextStyle(color = Color.White), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = notes.description, style = TextStyle(color =  cLGrey))
        }
    }
}
