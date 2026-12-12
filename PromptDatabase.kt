package com.example.promptvault.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Prompt::class], version = 1, exportSchema = false)
abstract class PromptDatabase : RoomDatabase() {
    abstract fun promptDao(): PromptDao
    companion object {
        @Volatile private var INSTANCE: PromptDatabase? = null
        fun get(context: Context): PromptDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, PromptDatabase::class.java, "promptvault.db").build().also { INSTANCE = it }
        }
    }
}
