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
        DreamPalette(0, "Lineage Aurora", intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A5F.toInt(), 0xFF155E75.toInt()), 0xFF0B1220.toInt(), 0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt(), 0xFF38BDF8.toInt()),
        DreamPalette(1, "Sunset Ember", intArrayOf(0xFF1C1626.toInt(), 0xFF5C2B42.toInt(), 0xFF9A4E3C.toInt()), 0xFF14101B.toInt(), 0xFFF1F5F9.toInt(), 0xFFCBD5E1.toInt(), 0xFFE08E6D.toInt()),
        DreamPalette(2, "Nordic Moss", intArrayOf(0xFF0D1F1E.toInt(), 0xFF1B433F.toInt(), 0xFF2D6A62.toInt()), 0xFF091615.toInt(), 0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt(), 0xFF52B7A8.toInt()),
        DreamPalette(3, "Violet Pulse", intArrayOf(0xFF151026.toInt(), 0xFF3B2866.toInt(), 0xFF63428C.toInt()), 0xFF100C1D.toInt(), 0xFFEDE9FE.toInt(), 0xFFC4B5FD.toInt(), 0xFFA78BFA.toInt()),
        DreamPalette(4, "Slate Copper", intArrayOf(0xFF111827.toInt(), 0xFF273244.toInt(), 0xFF6E4B3A.toInt()), 0xFF0D121C.toInt(), 0xFFE5E7EB.toInt(), 0xFF9CA3AF.toInt(), 0xFFC48B6A.toInt()),
        DreamPalette(5, "Deep Cobalt", intArrayOf(0xFF0B1120.toInt(), 0xFF172C54.toInt(), 0xFF254E8A.toInt()), 0xFF080D18.toInt(), 0xFFE2E8F0.toInt(), 0xFF93C5FD.toInt(), 0xFF60A5FA.toInt()),
        DreamPalette(6, "Crimson Dusk", intArrayOf(0xFF1C1017.toInt(), 0xFF542333.toInt(), 0xFF843B4E.toInt()), 0xFF140B11.toInt(), 0xFFF1F5F9.toInt(), 0xFFD1B3BC.toInt(), 0xFFC76D82.toInt()),
        DreamPalette(7, "Teal Horizon", intArrayOf(0xFF0B1F2A.toInt(), 0xFF16475C.toInt(), 0xFF236E7A.toInt()), 0xFF08161E.toInt(), 0xFFE2E8F0.toInt(), 0xFF99C2CC.toInt(), 0xFF4FA3B0.toInt()),
        DreamPalette(8, "Amber Sand", intArrayOf(0xFF1C1917.toInt(), 0xFF3F3428.toInt(), 0xFF7A5C38.toInt()), 0xFF141210.toInt(), 0xFFF1F5F9.toInt(), 0xFFD6C7B2.toInt(), 0xFFC29B61.toInt()),
        DreamPalette(9, "Monolith Night", intArrayOf(0xFF0B0D10.toInt(), 0xFF1C2026.toInt(), 0xFF2E343D.toInt()), 0xFF090B0E.toInt(), 0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt(), 0xFF7C8796.toInt())
    )

    fun get(id: Int): DreamPalette = palettes[id.coerceIn(0, palettes.lastIndex)]
}