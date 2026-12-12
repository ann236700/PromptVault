package com.example.promptvault.data

import kotlinx.coroutines.flow.Flow

class PromptRepository(private val dao: PromptDao) {
    fun all(): Flow<List<Prompt>> = dao.observeAll()
    fun favorites(): Flow<List<Prompt>> = dao.observeFavorites()
    suspend fun save(prompt: Prompt) { if (prompt.id == 0L) dao.insert(prompt) else dao.update(prompt) }
    suspend fun delete(prompt: Prompt) = dao.delete(prompt)
    suspend fun toggleFavorite(id: Long) = dao.toggleFavorite(id)
    suspend fun recordUse(id: Long) = dao.recordUse(id)
}
