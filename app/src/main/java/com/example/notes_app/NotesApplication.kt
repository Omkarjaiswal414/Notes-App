package com.example.notes_app

import android.app.Application

class NotesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize the Graph with application context
        Graph.provide(this)
    }
}