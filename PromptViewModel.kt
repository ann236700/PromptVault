package com.example.promptvault.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.promptvault.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PromptViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = PromptRepository(PromptDatabase.get(app).promptDao())
    init { viewModelScope.launch {
        val existing = PromptDatabase.get(app).promptDao().getAllOnce()
        val known = existing.map { it.category + "|" + it.title }.toSet()
        PromptCatalog.builtIns().filter { (it.category + "|" + it.title) !in known }.forEach { repo.save(it) }
    } }
    val prompts = repo.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorites = repo.favorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(prompt: Prompt) = viewModelScope.launch { repo.save(prompt) }
    fun importPrompts(items: List<Prompt>) = viewModelScope.launch { items.forEach { repo.save(it.copy(id = 0, favorite = false, usageCount = 0)) } }
    fun delete(prompt: Prompt) = viewModelScope.launch { repo.delete(prompt) }
    fun toggleFavorite(id: Long) = viewModelScope.launch { repo.toggleFavorite(id) }
    fun recordUse(id: Long) = viewModelScope.launch { repo.recordUse(id) }
}
