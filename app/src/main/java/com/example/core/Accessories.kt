package com.example.core

data class AccessoryDef(
    val key: String,
    val requiredStage: Int,
    val titleEn: String,
    val titleAr: String
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.AR) titleAr else titleEn
}

object Accessories {
    const val KEY_NONE = "none"
    const val KEY_SPROUT = "sprout"
    const val KEY_YUZU = "yuzu"
    const val KEY_BLOSSOM = "blossom"
    const val KEY_SCARF = "scarf"
    const val KEY_HALO = "halo"
    const val KEY_STARS = "stars"
    const val KEY_CROWN = "crown"

    val ALL: List<AccessoryDef> = listOf(
        AccessoryDef(KEY_NONE, 1, "Natural", "طبيعي"),
        AccessoryDef(KEY_SPROUT, 2, "Sprout", "برعم"),
        AccessoryDef(KEY_YUZU, 3, "Yuzu", "يوسفي"),
        AccessoryDef(KEY_BLOSSOM, 4, "Blossom", "زهرة"),
        AccessoryDef(KEY_SCARF, 5, "Scarf", "وشاح"),
        AccessoryDef(KEY_HALO, 6, "Gold Halo", "هالة ذهبية"),
        AccessoryDef(KEY_STARS, 7, "Starlight", "نجوم"),
        AccessoryDef(KEY_CROWN, 8, "Crown", "تاج")
    )

    fun isUnlocked(key: String, currentStageNumber: Int): Boolean {
        val def = ALL.firstOrNull { it.key == key } ?: return key == KEY_NONE
        return currentStageNumber >= def.requiredStage
    }

    fun byKey(key: String?): AccessoryDef =
        ALL.firstOrNull { it.key == key } ?: ALL.first()
}
