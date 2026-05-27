package com.example.coursework.presentation

import com.example.coursework.data.Note

sealed interface NotesUi {
    object Loading : NotesUi
    object Empty : NotesUi
    data class Success(val notes: List<Note>) : NotesUi
}