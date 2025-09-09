package com.example.notes_app


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.notes_app.data.Note
import com.example.notes_app.databinding.ItemNoteBinding
import java.text.SimpleDateFormat
import java.util.*

class NoteAdapter(
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    private val cardColors = listOf(
        R.color.card_yellow,
        R.color.card_green,
        R.color.card_purple,
        R.color.card_blue,
        R.color.card_orange,
        R.color.card_pink
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.apply {
                tvTitle.text = if (note.title.isEmpty()) "Untitled" else note.title
                tvContent.text = note.content
                tvDate.text = formatDate(note.date)

                // Set card color based on note id
                val colorIndex = (note.id % cardColors.size).toInt()
                val color = ContextCompat.getColor(root.context, cardColors[colorIndex])
                root.setCardBackgroundColor(color)

                // Set click listeners
                root.setOnClickListener { onEditClick(note) }
                btnEdit.setOnClickListener { onEditClick(note) }
                btnDelete.setOnClickListener { onDeleteClick(note) }
            }
        }
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("EEE dd MMM", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }
}