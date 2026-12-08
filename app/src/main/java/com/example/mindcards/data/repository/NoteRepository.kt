package com.example.mindcards.data.repository

import com.example.mindcards.data.database.NoteDao
import com.example.mindcards.data.model.Note

class NoteRepository(
    private val noteDao: NoteDao
) {
    fun getAllNotes() = noteDao.getAllNotes()

    suspend fun insert(note: Note) {
        noteDao.insert(note)
    }

    suspend fun update(note: Note) {
        noteDao.update(note)
    }

    suspend fun delete(note: Note) {
        noteDao.delete(note)
    }
}