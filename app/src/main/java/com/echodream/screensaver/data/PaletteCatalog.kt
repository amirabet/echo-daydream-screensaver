package com.echodream.screensaver.data

import android.graphics.Color

data class DreamPalette(
    val id: Int,
    val name: String,
    val colors: IntArray
) {
    val gradientColors: IntArray
        get() = colors
    val defaultCardBg: Int
        get() = colors[0]
    val primaryText: Int
        get() = colors[4]
    val secondaryText: Int
        get() = colors[3]
    val accent: Int
        get() = colors[2]

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DreamPalette) return false

        return id == other.id &&
            name == other.name &&
            colors.contentEquals(other.colors)
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + name.hashCode()
        result = 31 * result + colors.contentHashCode()
        return result
    }
}

object PaletteCatalog {
    val palettes: List<DreamPalette> = listOf(
        palette(0, "Midnight", "#0F172A", "#1E293B", "#334155", "#94A3B8", "#F8FAFC"),
        palette(1, "Ocean", "#082F49", "#0C4A6E", "#0369A1", "#A5F3FC", "#ECFEFF"),
        palette(2, "Aurora", "#172554", "#312E81", "#581C87", "#C4B5FD", "#F8FAFC"),
        palette(3, "Sunset", "#431407", "#7C2D12", "#9A3412", "#FDBA74", "#FFF7ED"),
        palette(4, "Forest", "#052E16", "#14532D", "#166534", "#BBF7D0", "#F0FDF4"),
        palette(5, "Royal", "#2E1065", "#4C1D95", "#6D28D9", "#DDD6FE", "#FAF5FF"),
        palette(6, "Rose", "#4C0519", "#881337", "#9F1239", "#FECDD3", "#FFF1F2"),
        palette(7, "Slate", "#111827", "#1F2937", "#374151", "#D1D5DB", "#F9FAFB"),
        palette(8, "Ember", "#431407", "#7C2D12", "#C2410C", "#FED7AA", "#FFF7ED"),
        palette(9, "Teal", "#134E4A", "#115E59", "#0F766E", "#99F6E4", "#F0FDFA")
    )

    fun get(id: Int): DreamPalette =
        palettes.getOrNull(id.coerceIn(palettes.indices)) ?: palettes.first()

    private fun palette(
        id: Int,
        name: String,
        vararg values: String
    ): DreamPalette {
        require(values.size == 5) { "Each palette requires 5 color values" }
        return DreamPalette(
            id = id,
            name = name,
            colors = values.map { Color.parseColor(it) }.toIntArray()
        )
    }
}
