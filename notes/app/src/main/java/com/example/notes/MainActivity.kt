package com.example.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.navigation.compose.rememberNavController
import com.example.notes.data.local.NotesDb
import com.example.notes.data.repository.NotesRepository
import com.example.notes.ui.navigation.NotesNavGraph
import com.example.notes.ui.theme.NotesAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            NotesDb::class.java,
            "notes_db"
        ).build()

        val repository = NotesRepository(db.noteDao())

        setContent {
            NotesAppTheme {
                // NavController created inside NavGraph; keeping this minimal
                NotesNavGraph(repository = repository)
            }
        }
    }
}
