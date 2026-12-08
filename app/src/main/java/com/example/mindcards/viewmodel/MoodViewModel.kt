package com.example.mindcards.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindcards.data.database.AppDatabase
import com.example.mindcards.data.model.Mood
import com.example.mindcards.data.repository.MoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: MoodRepository

    private val _moods = MutableStateFlow<List<Mood>>(emptyList())
    val moods: StateFlow<List<Mood>> = _moods

    init {
        val dao = AppDatabase.getDatabase(application).moodDao()
        repository = MoodRepository(dao)

        viewModelScope.launch {
            repository.getAllMoods().collect {
                _moods.value = it
            }
        }
    }

    fun saveMood(moodName: String, note: String) {
        viewModelScope.launch {
            val today = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(Date())

            val existingMood = _moods.value.firstOrNull {
                it.date == today
            }

            if (existingMood != null) {
                repository.update(
                    existingMood.copy(
                        mood = moodName,
                        note = note
                    )
                )
            } else {
                repository.insert(
                    Mood(
                        mood = moodName,
                        note = note,
                        date = today
                    )
                )
            }
        }
    }

    fun deleteMood(mood: Mood) {
        viewModelScope.launch {
            repository.delete(mood)
        }
    }
}