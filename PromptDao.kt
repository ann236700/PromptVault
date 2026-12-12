package com.example.promptvault.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PromptDao {
    @Query("SELECT * FROM prompts ORDER BY createdAt DESC") fun observeAll(): Flow<List<Prompt>>
    @Query("SELECT * FROM prompts WHERE favorite = 1 ORDER BY createdAt DESC") fun observeFavorites(): Flow<List<Prompt>>
    @Query("SELECT * FROM prompts WHERE id = :id") suspend fun getById(id: Long): Prompt?
    @Query("SELECT COUNT(*) FROM prompts") suspend fun count(): Int
    @Query("SELECT * FROM prompts") suspend fun getAllOnce(): List<Prompt>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(prompt: Prompt): Long
    @Update suspend fun update(prompt: Prompt)
    @Delete suspend fun delete(prompt: Prompt)
    @Query("UPDATE prompts SET favorite = NOT favorite WHERE id = :id") suspend fun toggleFavorite(id: Long)
    @Query("UPDATE prompts SET usageCount = usageCount + 1 WHERE id = :id") suspend fun recordUse(id: Long)
}
