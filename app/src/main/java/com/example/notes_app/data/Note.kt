package com.example.notes_app.data


import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes-table")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "note-title")
    val title: String = "",

    @ColumnInfo(name = "note-content")
    val content: String = "",

    @ColumnInfo(name = "date")
    val date: Long = System.currentTimeMillis()
)