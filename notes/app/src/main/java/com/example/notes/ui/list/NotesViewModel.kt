package com.example.notes.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.local.Note
import com.example.notes.data.repository.NotesRepository
import com.example.notes.domain.model.SortOrder
import com.example.notes.domain.model.SortSpec
import com.example.notes.domain.model.SortType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val sortSpec: SortSpec = SortSpec()
)

class NotesViewModel(
    private val repository: NotesRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortSpec = MutableStateFlow(SortSpec())

    private val _notes: Flow<List<Note>> = repository.getAllNotes()

    val uiState: StateFlow<NotesUiState> = combine(
        _notes, _searchQuery, _sortSpec
    ) { notes, query, sortSpec ->
        NotesUiState(
            notes = applySearchAndSort(notes, query, sortSpec),
            searchQuery = query,
            sortSpec = sortSpec
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortSpec(spec: SortSpec) {
        _sortSpec.value = spec
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    private fun applySearchAndSort(
        notes: List<Note>,
        query: String,
        sortSpec: SortSpec
    ): List<Note> {
        var filtered = notes
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.content.contains(query, ignoreCase = true)
            }
        }

        return when (sortSpec.type) {
            SortType.TITLE -> {
                if (sortSpec.order == SortOrder.ASCENDING)
                    filtered.sortedBy { it.title.lowercase() }
                else
                    filtered.sortedByDescending { it.title.lowercase() }
            }
            SortType.DATE_CREATED -> {
                if (sortSpec.order == SortOrder.ASCENDING)
                    filtered.sortedBy { it.createdAt }
                else
                    filtered.sortedByDescending { it.createdAt }
            }
            SortType.DATE_UPDATED -> {
                if (sortSpec.order == SortOrder.ASCENDING)
                    filtered.sortedBy { it.updatedAt }
                else
                    filtered.sortedByDescending { it.updatedAt }
            }
        }
    }
}
