package com.example.mindcards.data.database

import androidx.room.*
import com.example.mindcards.data.model.Mood
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {

    @Query("SELECT * FROM moods ORDER BY id DESC")
    fun getAllMoods(): Flow<List<Mood>>

    @Insert
    suspend fun insert(mood: Mood)

    @Update
    suspend fun update(mood: Mood)

    @Delete
    suspend fun delete(mood: Mood)
}