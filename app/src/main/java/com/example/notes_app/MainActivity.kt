package com.example.notes_app

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.notes_app.data.Note
import com.example.notes_app.databinding.ActivityMainBinding
import com.example.notes_app.databinding.DialogNoteBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteAdapter: NoteAdapter
    private val viewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeNotes()
        setupFab()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Notes"
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onEditClick = { note -> showNoteDialog(note) },
            onDeleteClick = { note -> showDeleteConfirmation(note) }
        )

        binding.recyclerView.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            adapter = noteAdapter
        }
    }

    private fun observeNotes() {
        lifecycleScope.launch {
            viewModel.getAllNotes.collect { notes ->
                noteAdapter.submitList(notes)
                binding.emptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            showNoteDialog(null)
        }
    }

    private fun showNoteDialog(note: Note?) {
        val dialogBinding = DialogNoteBinding.inflate(LayoutInflater.from(this))

        // Set dialog title and populate fields if editing
        if (note != null) {
            dialogBinding.tvDialogTitle.text = "Edit Note"
            dialogBinding.etTitle.setText(note.title)
            dialogBinding.etContent.setText(note.content)
        } else {
            dialogBinding.tvDialogTitle.text = "Add Note"
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.etTitle.text.toString().trim()
            val content = dialogBinding.etContent.text.toString().trim()

            if (title.isBlank() && content.isBlank()) {
                Toast.makeText(this, "Please enter title or content", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (note == null) {
                // Add new note
                viewModel.addNote(
                    Note(
                        title = title,
                        content = content,
                        date = System.currentTimeMillis()
                    )
                )
            } else {
                // Update existing note
                viewModel.updateNote(
                    note.copy(
                        title = title,
                        content = content,
                        date = System.currentTimeMillis()
                    )
                )
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showDeleteConfirmation(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}