package com.bruce.alp.data.model

/**
 * Kelompok alat untuk filter di daftar gerakan.
 * Pencocokan lewat kata kunci pada teks equipment (data API berbahasa Inggris,
 * data contoh berbahasa Indonesia), jadi dua-duanya tertangani.
 */
enum class EquipmentFilter(val label: String, private val keywords: List<String>) {
    TANPA_ALAT("Tanpa alat", listOf("body weight", "bodyweight", "berat badan", "tanpa")),
    DUMBEL("Dumbel", listOf("dumbbell", "dumbel")),
    BARBEL("Barbel", listOf("barbell", "barbel")),
    MESIN("Mesin", listOf("machine", "mesin", "cable", "kabel", "leverage", "smith", "sled")),
    LAINNYA("Alat lain", emptyList());

    fun matches(equipment: String): Boolean {
        val text = equipment.trim().lowercase()
        return when (this) {
            TANPA_ALAT -> text == "-" || text.isEmpty() || keywords.any { text.contains(it) }
            LAINNYA -> entries.filter { it != LAINNYA }.none { it.matches(equipment) }
            else -> keywords.any { text.contains(it) }
        }
    }
}
