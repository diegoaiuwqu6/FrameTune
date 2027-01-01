package com.frametune.optimizer

import kotlin.math.roundToInt

data class ResolutionPreset(val label: String, val width: Int, val height: Int)

data class ScaledResolution(
    val width: Int,
    val height: Int,
    val density: Int,
    val pixelReductionPercent: Int
)

object ResolutionScaler {
    val presets = listOf(
        ResolutionPreset("FHD+ · 1080 × 2400", 1080, 2400),
        ResolutionPreset("FHD+ · 1080 × 2460", 1080, 2460),
        ResolutionPreset("HD+ · 720 × 1600", 720, 1600),
        ResolutionPreset("QHD+ · 1440 × 3200", 1440, 3200)
    )

    fun calculate(preset: ResolutionPreset, scalePercent: Int, baseDensity: Int = 420): ScaledResolution {
        val factor = scalePercent.coerceIn(50, 100) / 100.0
        fun even(value: Double): Int = (value.roundToInt().coerceAtLeast(2) / 2) * 2
        val width = even(preset.width * factor)
        val height = even(preset.height * factor)
        val density = (baseDensity * factor).roundToInt().coerceAtLeast(160)
        val reduction = (100.0 * (1.0 - factor * factor)).roundToInt().coerceIn(0, 75)
        return ScaledResolution(width, height, density, reduction)
    }

    fun applyCommand(value: ScaledResolution): String =
        "wm size ${value.width}x${value.height} && wm density ${value.density}"

    fun restoreCommand(): String =
        "wm size reset && wm density reset && settings delete system peak_refresh_rate && settings delete system min_refresh_rate"
}
