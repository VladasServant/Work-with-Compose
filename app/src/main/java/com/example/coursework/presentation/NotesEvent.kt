package com.example.coursework.presentation

sealed interface NotesEvent {
    data class ShowMessage(val message: String) : NotesEvent
}