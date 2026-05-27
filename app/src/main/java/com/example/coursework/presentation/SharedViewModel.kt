package com.example.coursework.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coursework.data.Note
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SharedViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<NotesUi>(NotesUi.Loading)
    val uiState: StateFlow<NotesUi> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<NotesEvent>()
    val events: SharedFlow<NotesEvent> = _events.asSharedFlow()

    private val notesList = mutableListOf<Note>()
    private var currentId = 0

    init {
        viewModelScope.launch {
            delay(1000)
            checkAndUpdateState()
        }
    }

    fun addNote(text: String) {
        if (text.isNotBlank()) {
            notesList.add(Note(id = currentId++, text = text))
            checkAndUpdateState()
            sendMessage("Нотатку успішно додано!")
        }
    }

    fun updateNote(id: Int, newText: String) {
        if (newText.isNotBlank()) {
            val index = notesList.indexOfFirst { it.id == id }
            if (index != -1) {
                notesList[index] = notesList[index].copy(text = newText)
                checkAndUpdateState()
                sendMessage("Нотатку оновлено!")
            }
        }
    }

    fun deleteNote(id: Int) {
        notesList.removeAll { it.id == id }
        checkAndUpdateState()
        sendMessage("Нотатку видалено")
    }

    private fun checkAndUpdateState() {
        if (notesList.isEmpty()) {
            _uiState.value = NotesUi.Empty
        } else {
            _uiState.value = NotesUi.Success(notesList.toList())
        }
    }

    private fun sendMessage(message: String) {
        viewModelScope.launch {
            _events.emit(NotesEvent.ShowMessage(message))
        }
    }
}