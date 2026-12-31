package com.zfl.launcher.settings

import com.zfl.launcher.ui.onboarding.FLAG_DRAWABLES
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageChoiceTest {
    private val supported = listOf("en", "ru", "pl", "uk", "be", "es", "fr", "it", "de", "zh-Hans", "ja", "pt", "kk", "tr", "sr")

    @Test
    fun defaultFollowsFirstSupportedSystemLanguage() {
        assertEquals("ru", defaultLanguage(supported, listOf("ru-RU", "en-US")))
        assertEquals("ru", defaultLanguage(supported, listOf("ko-KR", "ru-RU")))
        assertEquals("en", defaultLanguage(supported, listOf("en-GB")))
    }

    @Test
    fun unsupportedSystemLanguageFallsBackToEnglish() {
        assertEquals("en", defaultLanguage(supported, listOf("ko-KR", "ar-EG")))
        assertEquals("en", defaultLanguage(supported, emptyList()))
    }

    @Test
    fun overrideIsSelectedOverSystem() {
        assertEquals("en", selectedLanguage(supported, override = "en", systemTags = listOf("ru-RU")))
        assertEquals("ru", selectedLanguage(supported, override = null, systemTags = listOf("ru-RU")))
        // A stored language that is no longer offered falls back to the system one.
        assertEquals("ru", selectedLanguage(supported, override = "ko", systemTags = listOf("ru-RU")))
    }

    @Test
    fun choosingTheSystemLanguageFollowsTheSystem() {
        assertNull(languageToStore("ru", supported, listOf("ru-RU")))
        assertEquals("en", languageToStore("en", supported, listOf("ru-RU")))
        assertNull(languageToStore("en", supported, listOf("ko-KR")))
    }

    @Test
    fun flagsComeFromTheTableWithGlobeFallback() {
        assertEquals("US", flagRegion("en"))
        assertEquals("RU", flagRegion("ru-RU"))
        assertNull(flagRegion("ko"))
        assertTrue(FLAG_DRAWABLES.keys.containsAll(FLAG_REGIONS.values))
    }

    @Test
    fun addedLanguagesMatchRegionalTagsAndKeepExplicitChoices() {
        val regions = mapOf("pl" to "PL", "uk" to "UA", "be" to "BY", "es" to "ES", "fr" to "FR", "it" to "IT",
            "de" to "DE", "zh-Hans" to "CN", "ja" to "JP", "pt" to "PT",
            "kk" to "KZ", "tr" to "TR", "sr" to "RS")
        regions.forEach { (language, region) ->
            val tag = "$language-$region"
            assertEquals(language, defaultLanguage(supported, listOf("ko-KR", tag)))
            assertEquals(language, selectedLanguage(supported, tag, listOf("en-US")))
            assertEquals(language, languageToStore(language, supported, listOf("en-US")))
            assertNull(languageToStore(language, supported, listOf(tag)))
            assertEquals(region, flagRegion(tag))
        }
        assertEquals("es", defaultLanguage(supported, listOf("es-MX")))
        assertEquals("fr", defaultLanguage(supported, listOf("fr-CA")))
        assertEquals("zh-Hans", defaultLanguage(supported, listOf("zh-CN")))
        assertEquals("zh-Hans", defaultLanguage(supported, listOf("zh-SG")))
        assertEquals("pt", defaultLanguage(supported, listOf("pt-BR")))
        assertEquals("sr", defaultLanguage(supported, listOf("sr-Cyrl-RS")))
    }
}
