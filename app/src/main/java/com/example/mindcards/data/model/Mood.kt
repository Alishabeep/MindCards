package com.example.mindcards.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "moods")
data class Mood(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val mood: String,
    val note: String = "",
    val date: String
)
