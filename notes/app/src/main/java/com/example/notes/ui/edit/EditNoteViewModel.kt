package com.example.notes.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.local.Note
import com.example.notes.data.repository.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class EditNoteUiState(
    val noteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val isSaved: Boolean = false
)

class EditNoteViewModel(
    private val repository: NotesRepository,
    private val noteId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditNoteUiState(noteId = noteId))
    val uiState: StateFlow<EditNoteUiState> = _uiState

    init {
        if (noteId != null) {
            viewModelScope.launch {
                repository.getNoteById(noteId)?.let { note ->
                    _uiState.value = _uiState.value.copy(
                        title = note.title,
                        content = note.content
                    )
                }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.value = _uiState.value.copy(title = newTitle)
    }

    fun onContentChange(newContent: String) {
        _uiState.value = _uiState.value.copy(content = newContent)
    }

    fun saveNote() {
        viewModelScope.launch {
            val state = _uiState.value
            val existingCreatedAt = state.noteId?.let { id ->
                repository.getNoteById(id)?.createdAt
            }
            val now = System.currentTimeMillis()
            val note = Note(
                id = state.noteId ?: 0L,
                title = state.title,
                content = state.content,
                createdAt = existingCreatedAt ?: now,
                updatedAt = now
            )
            repository.upsertNote(note)
            _uiState.value = state.copy(isSaved = true)
        }
    }
}
