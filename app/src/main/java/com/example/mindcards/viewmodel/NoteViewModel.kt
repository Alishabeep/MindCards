package com.example.mindcards.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindcards.data.database.AppDatabase
import com.example.mindcards.data.model.Note
import com.example.mindcards.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: NoteRepository

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes

    init {
        val dao = AppDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(dao)

        viewModelScope.launch {
            repository.getAllNotes().collect { result ->
                _notes.value = result
            }
        }
    }

    fun addNote(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return

        viewModelScope.launch {
            repository.insert(
                Note(
                    title = title.trim(),
                    content = content.trim()
                )
            )
        }
    }

    fun updateNote(note: Note, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return

        viewModelScope.launch {
            repository.update(
                note.copy(
                    title = title.trim(),
                    content = content.trim(),
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }
}