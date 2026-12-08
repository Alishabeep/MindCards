
package com.example.mindcards.data.repository

import com.example.mindcards.data.database.FlashcardDao
import com.example.mindcards.data.model.Flashcard

class FlashcardRepository(
    private val flashcardDao: FlashcardDao
) {

    fun getAllFlashcards() =
        flashcardDao.getAllFlashcards()

    fun getByCategory(category: String) =
        flashcardDao.getByCategory(category)

    suspend fun insert(flashcard: Flashcard) {
        flashcardDao.insert(flashcard)
    }

    suspend fun update(flashcard: Flashcard) {
        flashcardDao.update(flashcard)
    }

    suspend fun delete(flashcard: Flashcard) {
        flashcardDao.delete(flashcard)
    }
}
