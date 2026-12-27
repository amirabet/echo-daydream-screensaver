package com.echodream.screensaver.data

import android.graphics.Color

data class DreamPalette(
    val id: Int,
    val name: String,
    val gradientColors: IntArray,
    val defaultCardBg: Int,
    val primaryText: Int,
    val secondaryText: Int,
    val accent: Int
)

object PaletteCatalog {
    val palettes: List<DreamPalette> = listOf(
        DreamPalette(0, "Lineage Aurora", intArrayOf(0xFF0F172A.toInt(), 0xFF1D4ED8.toInt(), 0xFF06B6D4.toInt(), 0xFF10B981.toInt(), 0xFF0F172A.toInt()), 0xFF0B1220.toInt(), Color.WHITE, 0xFFCBD5E1.toInt(), 0xFF38BDF8.toInt()),
        DreamPalette(1, "Sunset Ember", intArrayOf(0xFF1E1B4B.toInt(), 0xFF9D174D.toInt(), 0xFFEA580C.toInt(), 0xFFF59E0B.toInt(), 0xFF1E1B4B.toInt()), 0xFF181123.toInt(), Color.WHITE, 0xFFFDE68A.toInt(), 0xFFFB923C.toInt()),
        DreamPalette(2, "Nordic Moss", intArrayOf(0xFF062C2B.toInt(), 0xFF0F766E.toInt(), 0xFF2DD4BF.toInt(), 0xFF84CC16.toInt(), 0xFF062C2B.toInt()), 0xFF071D1C.toInt(), Color.WHITE, 0xFFD9F99D.toInt(), 0xFF34D399.toInt()),
        DreamPalette(3, "Violet Pulse", intArrayOf(0xFF180A2E.toInt(), 0xFF5B21B6.toInt(), 0xFFC026D3.toInt(), 0xFF38BDF8.toInt(), 0xFF180A2E.toInt()), 0xFF130924.toInt(), Color.WHITE, 0xFFF5D0FE.toInt(), 0xFFE879F9.toInt()),
        DreamPalette(4, "Slate Copper", intArrayOf(0xFF111827.toInt(), 0xFF374151.toInt(), 0xFFB45309.toInt(), 0xFFD97706.toInt(), 0xFF111827.toInt()), 0xFF111318.toInt(), Color.WHITE, 0xFFE5E7EB.toInt(), 0xFFFBBF24.toInt()),
        DreamPalette(5, "Deep Cobalt", intArrayOf(0xFF090D16.toInt(), 0xFF1E3A8A.toInt(), 0xFF2563EB.toInt(), 0xFF60A5FA.toInt(), 0xFF090D16.toInt()), 0xFF0A1020.toInt(), Color.WHITE, 0xFFBFDBFE.toInt(), 0xFF93C5FD.toInt()),
        DreamPalette(6, "Crimson Dusk", intArrayOf(0xFF1F0A14.toInt(), 0xFF881337.toInt(), 0xFFE11D48.toInt(), 0xFFFB7185.toInt(), 0xFF1F0A14.toInt()), 0xFF190A10.toInt(), Color.WHITE, 0xFFFECDD3.toInt(), 0xFFF43F5E.toInt()),
        DreamPalette(7, "Teal Horizon", intArrayOf(0xFF082F49.toInt(), 0xFF0369A1.toInt(), 0xFF0D9488.toInt(), 0xFF67E8F9.toInt(), 0xFF082F49.toInt()), 0xFF081F2E.toInt(), Color.WHITE, 0xFFCFFAFE.toInt(), 0xFF22D3EE.toInt()),
        DreamPalette(8, "Amber Sand", intArrayOf(0xFF292524.toInt(), 0xFF78350F.toInt(), 0xFFD97706.toInt(), 0xFFFDE047.toInt(), 0xFF292524.toInt()), 0xFF1C1917.toInt(), Color.WHITE, 0xFFFEF08A.toInt(), 0xFFFACC15.toInt()),
        DreamPalette(9, "Monolith Night", intArrayOf(0xFF09090B.toInt(), 0xFF27272A.toInt(), 0xFF3F3F46.toInt(), 0xFF71717A.toInt(), 0xFF09090B.toInt()), 0xFF121215.toInt(), Color.WHITE, 0xFFD4D4D8.toInt(), 0xFFA1A1AA.toInt()))

    fun get(id: Int): DreamPalette = palettes[id.coerceIn(0, palettes.lastIndex)]
}