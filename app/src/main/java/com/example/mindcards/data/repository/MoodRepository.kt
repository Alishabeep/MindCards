package com.example.mindcards.data.repository

import com.example.mindcards.data.database.MoodDao
import com.example.mindcards.data.model.Mood

class MoodRepository(private val moodDao: MoodDao) {

    fun getAllMoods() = moodDao.getAllMoods()

    suspend fun insert(mood: Mood) {
        moodDao.insert(mood)
    }

    suspend fun update(mood: Mood) {
        moodDao.update(mood)
    }

    suspend fun delete(mood: Mood) {
        moodDao.delete(mood)
    }
}