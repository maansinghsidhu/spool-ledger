package io.appfactory.spoolledger.ui.theme

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.appfactory.spoolledger.R

// Extruder Industrial — Light (Matte Prototyping Bench)
val LightBackground = Color(0xFFF5F6F8)
val LightSurface = Color(0xFFF5F6F8)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFEFEFF3)
val LightSurfaceContainer = Color(0xFFE6E8ED)
val LightSurfaceHigh = Color(0xFFDCE0E7)
val LightOnSurface = Color(0xFF141619)
val LightOnSurfaceVariant = Color(0xFF4B525E)
val LightOutline = Color(0xFF8891A0)
val LightOutlineVariant = Color(0xFFCFD4DE)
val LightPrimary = Color(0xFFC2410C)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFFEDD5)
val LightOnPrimaryContainer = Color(0xFF7C2D12)
val LightSecondary = Color(0xFF7C3AED)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFEDE9FE)
val LightOnSecondaryContainer = Color(0xFF4C1D95)
val LightTertiary = Color(0xFF047857)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFD1FAE5)
val LightOnTertiaryContainer = Color(0xFF064E3B)
val LightError = Color(0xFFDC2626)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

// Extruder Industrial — Dark (Anodized Extrusion Bench)
val DarkBackground = Color(0xFF141619)
val DarkSurface = Color(0xFF141619)
val DarkSurfaceLowest = Color(0xFF0E1013)
val DarkSurfaceLow = Color(0xFF1C1F24)
val DarkSurfaceContainer = Color(0xFF23272E)
val DarkSurfaceHigh = Color(0xFF2D323B)
val DarkOnSurface = Color(0xFFF1F3F6)
val DarkOnSurfaceVariant = Color(0xFFA6AFBD)
val DarkOutline = Color(0xFF6B7484)
val DarkOutlineVariant = Color(0xFF343A45)
val DarkPrimary = Color(0xFFFB923C)
val DarkOnPrimary = Color(0xFF2A0E02)
val DarkPrimaryContainer = Color(0xFF7C2D12)
val DarkOnPrimaryContainer = Color(0xFFFFEDD5)
val DarkSecondary = Color(0xFFA78BFA)
val DarkOnSecondary = Color(0xFF1E0B4B)
val DarkSecondaryContainer = Color(0xFF3B1E78)
val DarkOnSecondaryContainer = Color(0xFFEDE9FE)
val DarkTertiary = Color(0xFF34D399)
val DarkOnTertiary = Color(0xFF022C22)
val DarkTertiaryContainer = Color(0xFF065F46)
val DarkOnTertiaryContainer = Color(0xFFD1FAE5)
val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF450A0A)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

// Semantic Breakdown Colors
val ChartMaterial = Color(0xFFEA580C)
val ChartElectricity = Color(0xFF0284C7)
val ChartFailure = Color(0xFFD97706)
val ChartDepreciation = Color(0xFF64748B)
val ChartLabor = Color(0xFF7C3AED)
val ChartProfit = Color(0xFF10B981)

data class SwatchPreset(
    val name: String,
    val hex: Long,
) {
    @get:StringRes
    val labelRes: Int
        get() = swatchLabelRes(name)
}

@StringRes
fun swatchLabelRes(name: String): Int =
    when (name) {
        "Prusa Orange" -> R.string.swatch_prusa_orange
        "Machined Teal" -> R.string.swatch_machined_teal
        "Graphite" -> R.string.swatch_graphite
        "Calibration Violet" -> R.string.swatch_calibration_violet
        "Signal Yellow" -> R.string.swatch_signal_yellow
        "Cobalt Blue" -> R.string.swatch_cobalt_blue
        "Crimson Red" -> R.string.swatch_crimson_red
        "Emerald Green" -> R.string.swatch_emerald_green
        "Jet Black" -> R.string.swatch_jet_black
        else -> R.string.swatch_chalk_white
    }

val SpoolSwatchPresets: List<SwatchPreset> =
    listOf(
        SwatchPreset("Prusa Orange", 0xFFEA580C),
        SwatchPreset("Machined Teal", 0xFF0D9488),
        SwatchPreset("Graphite", 0xFF475569),
        SwatchPreset("Calibration Violet", 0xFF7C3AED),
        SwatchPreset("Signal Yellow", 0xFFEAB308),
        SwatchPreset("Cobalt Blue", 0xFF2563EB),
        SwatchPreset("Crimson Red", 0xFFDC2626),
        SwatchPreset("Emerald Green", 0xFF16A34A),
        SwatchPreset("Jet Black", 0xFF1F2937),
        SwatchPreset("Chalk White", 0xFFE2E8F0),
    )
