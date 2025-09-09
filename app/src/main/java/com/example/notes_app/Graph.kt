package com.example.notes_app

import android.content.Context
import androidx.room.Room
import com.example.notes_app.data.NoteDatabase
import com.example.notes_app.data.NoteRepository

object Graph {
    lateinit var database: NoteDatabase
        private set

    val noteRepository by lazy {
        NoteRepository(noteDao = database.noteDao())
    }

    fun provide(context: Context) {
        database = Room.databaseBuilder(
            context.applicationContext,
            NoteDatabase::class.java,
            "note_database"
        ).build()
    }
}