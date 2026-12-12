package com.example.promptvault.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prompts")
data class Prompt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val description: String,
    val body: String,
    val favorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val usageCount: Int = 0
)
