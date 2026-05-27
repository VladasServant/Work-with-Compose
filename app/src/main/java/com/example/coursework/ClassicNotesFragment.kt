package com.example.coursework

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coursework.presentation.NotesUi
import com.example.coursework.presentation.SharedViewModel
import kotlinx.coroutines.launch

class ClassicNotesFragment : Fragment(R.layout.fragment_classic_notes) {

    private lateinit var viewModel: SharedViewModel
    private lateinit var adapter: NotesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[SharedViewModel::class.java]

        val editTextNewNote = view.findViewById<EditText>(R.id.editTextNewNote)
        val buttonAddNote = view.findViewById<Button>(R.id.buttonAddNote)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewNotes)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBarLoading)
        val textViewEmpty = view.findViewById<TextView>(R.id.textViewEmpty)

        adapter = NotesAdapter { noteId ->
            viewModel.deleteNote(noteId)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        buttonAddNote.setOnClickListener {
            viewModel.addNote(editTextNewNote.text.toString())
            editTextNewNote.text.clear()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    progressBar.visibility = View.GONE
                    textViewEmpty.visibility = View.GONE
                    recyclerView.visibility = View.GONE
                    buttonAddNote.isEnabled = true

                    when (state) {
                        is NotesUi.Loading -> {
                            progressBar.visibility = View.VISIBLE
                            buttonAddNote.isEnabled = false
                        }
                        is NotesUi.Empty -> {
                            textViewEmpty.visibility = View.VISIBLE
                        }
                        is NotesUi.Success -> {
                            recyclerView.visibility = View.VISIBLE
                            adapter.submitList(state.notes)
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}