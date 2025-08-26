package com.example.notes.data.repository

import com.example.notes.data.local.Note
import com.example.notes.data.local.NoteDao
import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val noteDao: NoteDao
) {

    // Observe all notes (reactive stream)
    fun getAllNotes(): Flow<List<Note>> = noteDao.observeAll()

    // Get single note by ID
    suspend fun getNoteById(id: Long): Note? = noteDao.getById(id)

    // Insert or update
    suspend fun upsertNote(note: Note): Long = noteDao.upsert(note)

    // Delete by note
    suspend fun deleteNote(note: Note) = noteDao.delete(note)

    // Delete by ID
    suspend fun deleteNoteById(id: Long) = noteDao.deleteById(id)
}
