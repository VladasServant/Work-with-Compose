package com.example.coursework

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coursework.data.Note
import com.example.coursework.presentation.NotesEvent
import com.example.coursework.presentation.NotesUi
import com.example.coursework.presentation.SharedViewModel

@Composable
fun ComposeNoteScreen(viewModel: SharedViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var showAddDialog by remember { mutableStateOf(false) }
    var noteToEdit by remember { mutableStateOf<Note?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is NotesEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (uiState !is NotesUi.Loading) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Додати")
                }
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            when (val state = uiState) {
                is NotesUi.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is NotesUi.Empty -> {
                    Text(
                        "Список порожній. Натисніть + щоб додати нотатку",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is NotesUi.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.notes, key = { it.id }) { note ->
                            NoteItem(
                                note = note,
                                onDelete = { viewModel.deleteNote(note.id) },
                                onEdit = { noteToEdit = note }
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }

    if (showAddDialog) {
        NoteInputDialog(
            title = "Нова нотатка",
            initialText = "",
            onDismiss = { showAddDialog = false },
            onConfirm = { text ->
                viewModel.addNote(text)
                showAddDialog = false
            }
        )
    }

    noteToEdit?.let { note ->
        NoteInputDialog(
            title = "Редагувати нотатку",
            initialText = note.text,
            onDismiss = { noteToEdit = null },
            onConfirm = { newText ->
                viewModel.updateNote(note.id, newText)
                noteToEdit = null
            }
        )
    }
}

@Composable
fun NoteInputDialog(
    title: String,
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var inputText by remember { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(inputText) }) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Скасувати")
            }
        }
    )
}

@Composable
fun NoteItem(note: Note, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onEdit() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = note.text, modifier = Modifier.weight(1f))
            Button(onClick = onDelete) {
                Text("Видалити")
            }
        }
    }
}