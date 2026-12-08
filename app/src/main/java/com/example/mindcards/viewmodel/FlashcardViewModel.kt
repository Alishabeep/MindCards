
package com.example.mindcards.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindcards.data.database.AppDatabase
import com.example.mindcards.data.model.Flashcard
import com.example.mindcards.data.repository.FlashcardRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class   FlashcardViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        AppDatabase.getDatabase(application)

    private val repository =
        FlashcardRepository(database.flashcardDao())

    private val _flashcards =
        MutableStateFlow<List<Flashcard>>(emptyList())

    val flashcards: StateFlow<List<Flashcard>> =
        _flashcards.asStateFlow()

    private val _currentIndex =
        MutableStateFlow(0)

    val currentIndex: StateFlow<Int> =
        _currentIndex.asStateFlow()

    init {
        observeFlashcards()
        insertDefaultData()
    }

    private fun observeFlashcards() {
        viewModelScope.launch {
            repository.getAllFlashcards().collect { cards ->
                _flashcards.value = cards

                if (cards.isEmpty()) {
                    _currentIndex.value = 0
                } else if (_currentIndex.value >= cards.size) {
                    _currentIndex.value = 0
                }
            }
        }
    }

    private fun insertDefaultData() {
        viewModelScope.launch {
            val existingCards =
                repository.getAllFlashcards().first()

            if (existingCards.isEmpty()) {
                val defaultCards = listOf(
                    Flashcard(
                        question = "あ",
                        answer = "A",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana A."
                    ),
                    Flashcard(
                        question = "い",
                        answer = "I",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana I."
                    ),
                    Flashcard(
                        question = "う",
                        answer = "U",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana U."
                    ),
                    Flashcard(
                        question = "え",
                        answer = "E",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana E."
                    ),
                    Flashcard(
                        question = "お",
                        answer = "O",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana O."
                    ),
                    Flashcard(
                        question = "か",
                        answer = "Ka",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana Ka."
                    ),
                    Flashcard(
                        question = "き",
                        answer = "Ki",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana Ki."
                    ),
                    Flashcard(
                        question = "く",
                        answer = "Ku",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana Ku."
                    ),
                    Flashcard(
                        question = "け",
                        answer = "Ke",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana Ke."
                    ),
                    Flashcard(
                        question = "こ",
                        answer = "Ko",
                        category = "Hiragana",
                        language = "Japanese",
                        explanation = "Huruf Hiragana Ko."
                    )
                )

                defaultCards.forEach {
                    repository.insert(it)
                }
            }
        }
    }

    fun addFlashcard(
        question: String,
        answer: String,
        category: String,
        language: String,
        explanation: String
    ) {
        viewModelScope.launch {
            repository.insert(
                Flashcard(
                    question = question,
                    answer = answer,
                    category = category,
                    language = language,
                    explanation = explanation
                )
            )
        }
    }

    fun updateFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            repository.update(flashcard)
        }
    }

    fun deleteFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            repository.delete(flashcard)
        }
    }

    fun nextCard() {
        val cards = _flashcards.value

        if (cards.isNotEmpty()) {
            _currentIndex.value =
                (_currentIndex.value + 1) % cards.size
        }
    }

    fun previousCard() {
        val cards = _flashcards.value

        if (cards.isNotEmpty()) {
            _currentIndex.value =
                if (_currentIndex.value > 0)
                    _currentIndex.value - 1
                else cards.lastIndex
        }
    }

    fun shuffleCards() {
        _flashcards.value =
            _flashcards.value.shuffled()

        _currentIndex.value = 0
    }
}
