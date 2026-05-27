package com.example.coursework

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coursework.data.Note

class NotesAdapter(
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    private var notesList: List<Note> = emptyList()

    fun submitList(newList: List<Note>) {
        notesList = newList
        notifyDataSetChanged()
    }

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewNoteText: TextView = view.findViewById(R.id.textViewNoteText)
        val buttonDeleteNote: Button = view.findViewById(R.id.buttonDeleteNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        holder.textViewNoteText.text = note.text

        holder.buttonDeleteNote.setOnClickListener {
            onDeleteClick(note.id)
        }
    }

    override fun getItemCount(): Int = notesList.size
}