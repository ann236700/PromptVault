package com.example.promptvault

import com.example.promptvault.data.Prompt
import com.example.promptvault.data.PromptCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PromptModelTest {
    @Test fun promptDefaultsAreSafe() {
        val prompt = Prompt(title = "Example", category = "Writing", description = "Test", body = "Write something")
        assertEquals(0L, prompt.id)
        assertFalse(prompt.favorite)
        assertEquals(0, prompt.usageCount)
    }

    @Test fun builtInLibraryContainsAtLeastThreeHundredPrompts() {
        val builtIns = PromptCatalog.builtIns()
        assertEquals(true, builtIns.size >= 300)
        assertEquals(builtIns.size, builtIns.map { it.category + "|" + it.title }.distinct().size)
    }

    @Test fun builtInLibraryIncludesMajorAiPlatforms() {
        val categories = PromptCatalog.categories
        assertEquals(true, categories.containsAll(listOf("ChatGPT", "Gemini", "Claude", "Microsoft Copilot")))
    }

    @Test fun promptPreservesUserText() {
        val body = "Act as a tutor. Teach me [subject]."
        val prompt = Prompt(title = "Tutor", category = "Education", description = "Learn", body = body)
        assertEquals(body, prompt.body)
    }
}
