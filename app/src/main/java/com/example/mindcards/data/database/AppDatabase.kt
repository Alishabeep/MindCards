package com.example.mindcards.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mindcards.data.model.Flashcard
import com.example.mindcards.data.model.Note
import com.example.mindcards.data.model.Mood

@Database(
    entities = [
        Flashcard::class,
        Note::class,
        Mood::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun flashcardDao(): FlashcardDao
    abstract fun noteDao(): NoteDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mindcards_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}