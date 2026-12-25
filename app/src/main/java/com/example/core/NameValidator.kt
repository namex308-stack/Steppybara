package com.example.core

object NameValidator {
    const val MIN_LENGTH = 1
    const val MAX_LENGTH = 16

    // Allows Latin letters, Arabic script range, digits, and regular spaces only (no emojis/symbols).
    private val ALLOWED_REGEX = Regex("^[A-Za-z0-9\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF ]+$")

    fun normalize(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ")

    sealed interface ValidationResult {
        data class Valid(val cleaned: String) : ValidationResult
        data object Empty : ValidationResult
        data object TooLong : ValidationResult
        data object InvalidCharacters : ValidationResult
    }

    fun validate(raw: String): ValidationResult {
        val cleaned = normalize(raw)
        return when {
            cleaned.isEmpty() -> ValidationResult.Empty
            cleaned.length > MAX_LENGTH -> ValidationResult.TooLong
            !ALLOWED_REGEX.matches(cleaned) -> ValidationResult.InvalidCharacters
            else -> ValidationResult.Valid(cleaned)
        }
    }

    fun defaultName(language: AppLanguage): String =
        if (language == AppLanguage.AR) "موتشي" else "Mochi"

    private val ENGLISH_POOL = listOf(
        "Mochi", "Biscuit", "Pudding", "Nori", "Bobo", "Toast",
        "Matcha", "Waffle", "Clover", "Pebble", "Sunny", "Mango",
        "Miso", "Yuzu", "Cinnamon", "Butter", "Maple", "Tofu"
    )

    private val ARABIC_POOL = listOf(
        "موتشي", "بسكوت", "بودينغ", "زيتون", "دبدوب", "لولو",
        "كراميل", "مشمش", "سمسم", "لوزة", "عنبر", "فستق",
        "نور", "سحاب", "رغيف", "عسل", "موزة", "بندق"
    )

    fun suggestions(
        language: AppLanguage,
        personality: Personality,
        pageIndex: Int
    ): List<String> {
        val base = if (language == AppLanguage.AR) ARABIC_POOL else ENGLISH_POOL
        val rotatedByPersonality = when (personality) {
            Personality.CALM -> base
            Personality.PLAYFUL -> base.drop(2) + base.take(2)
            Personality.BRAVE -> base.drop(4) + base.take(4)
            Personality.SLEEPY -> base.drop(6) + base.take(6)
        }
        val pageCount = (rotatedByPersonality.size / 6).coerceAtLeast(1)
        val safePage = ((pageIndex % pageCount) + pageCount) % pageCount
        val start = safePage * 6
        return rotatedByPersonality.subList(start, (start + 6).coerceAtMost(rotatedByPersonality.size))
    }
}
