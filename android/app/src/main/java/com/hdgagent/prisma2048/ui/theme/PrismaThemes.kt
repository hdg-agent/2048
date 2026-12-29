package com.hdgagent.prisma2048.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.R
import com.hdgagent.prisma2048.model.ThemeId

/**
 * Distinct geometric vector watermark patterns drawn behind numerals in HIGH_CONTRAST mode
 * (and subtly selectable for accessibility) so every tile value is recognizable by shape + pattern.
 */
enum class TileWatermarkPattern {
    NONE,
    DOTS,
    DIAGONAL_STRIPES,
    CHEVRON,
    DIAMOND,
    CROSSHATCH,
    CONCENTRIC_RINGS,
    HEXAGON,
    STARBURST,
    WAVES,
    PRISM_CROWN
}

@Immutable
data class TileVisualStyle(
    val topColor: Color,
    val bottomColor: Color,
    val textColor: Color,
    val borderColor: Color = Color.Transparent,
    val glowColor: Color? = null,
    val isPrismatic: Boolean = false,
    val watermark: TileWatermarkPattern = TileWatermarkPattern.NONE
)

@Immutable
data class PrismaPalette(
    val id: ThemeId,
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val ambientOrbColors: List<Color>,
    val surfaceCard: Color,
    val surfaceCardElevated: Color,
    val surfaceBorder: Color,
    val boardSurface: Color,
    val boardBorder: Color,
    val emptyCellColor: Color,
    val emptyCellBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val feverSpectrum: List<Color>,
    val energyColor: Color,
    val frostTint: Color,
    val frostBorder: Color,
    val dangerColor: Color,
    val successColor: Color,
    val highContrastWatermarks: Boolean = false,
    val tileStyles: Map<Int, TileVisualStyle>,
    val superTileStyle: TileVisualStyle
) {
    fun styleForValue(value: Int): TileVisualStyle {
        return tileStyles[value] ?: superTileStyle
    }

    fun accentForHighestTile(highestTile: Int): Color {
        return when {
            highestTile >= 2048 -> feverSpectrum.first()
            highestTile >= 512 -> styleForValue(512).topColor
            highestTile >= 128 -> styleForValue(128).topColor
            highestTile >= 32 -> styleForValue(32).topColor
            else -> accentPrimary
        }
    }
}

object PrismaThemes {

    /**
     * World 1 (Default): CORAL SUN
     * Warm sunlit Mediterranean alabaster & glazed terracotta ceramic tiles.
     */
    val CoralSun = PrismaPalette(
        id = ThemeId.CORAL_SUN,
        isDark = false,
        backgroundTop = Color(0xFFFBF4EC),
        backgroundBottom = Color(0xFFF2E4D4),
        ambientOrbColors = listOf(
            Color(0xFFFFB074),
            Color(0xFFFF7A59),
            Color(0xFFF6C667),
            Color(0xFF4ECDC4)
        ),
        surfaceCard = Color(0xFFFFFBF7),
        surfaceCardElevated = Color(0xFFFFFFFF),
        surfaceBorder = Color(0xFFE7D6C4),
        boardSurface = Color(0xFFE6D5C3),
        boardBorder = Color(0xFFD6C0AA),
        emptyCellColor = Color(0xFFD8C4B0),
        emptyCellBorder = Color(0xFFCEB7A0),
        textPrimary = Color(0xFF2C1E16),
        textSecondary = Color(0xFF6B5446),
        textMuted = Color(0xFF967D6D),
        accentPrimary = Color(0xFFEB5A3C),
        accentSecondary = Color(0xFFF49D37),
        accentTertiary = Color(0xFF14A89B),
        feverSpectrum = listOf(
            Color(0xFFFF5E5B),
            Color(0xFFFFB400),
            Color(0xFF14B8A6),
            Color(0xFFF43F5E),
            Color(0xFFFF9F1C)
        ),
        energyColor = Color(0xFF0EA5A0),
        frostTint = Color(0xFF7DD3FC),
        frostBorder = Color(0xFFBAE6FD),
        dangerColor = Color(0xFFDC2626),
        successColor = Color(0xFF159A72),
        tileStyles = mapOf(
            2 to TileVisualStyle(
                topColor = Color(0xFFFFF8F0),
                bottomColor = Color(0xFFFBE9D7),
                textColor = Color(0xFF4B3427),
                borderColor = Color(0xFFEED7C2)
            ),
            4 to TileVisualStyle(
                topColor = Color(0xFFFEE3C4),
                bottomColor = Color(0xFFF8CA9C),
                textColor = Color(0xFF4A3022),
                borderColor = Color(0xFFEFB987)
            ),
            8 to TileVisualStyle(
                topColor = Color(0xFFFB9E58),
                bottomColor = Color(0xFFF07B32),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFBC85)
            ),
            16 to TileVisualStyle(
                topColor = Color(0xFFF56C4F),
                bottomColor = Color(0xFFE44A32),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFF947C)
            ),
            32 to TileVisualStyle(
                topColor = Color(0xFFE4413A),
                bottomColor = Color(0xFFC8242B),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFF6756F)
            ),
            64 to TileVisualStyle(
                topColor = Color(0xFFCC234C),
                bottomColor = Color(0xFFA0133A),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFEB5D7F)
            ),
            128 to TileVisualStyle(
                topColor = Color(0xFFF6C244),
                bottomColor = Color(0xFFDF9816),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFE08A),
                glowColor = Color(0xFFF5B32E)
            ),
            256 to TileVisualStyle(
                topColor = Color(0xFFF7A116),
                bottomColor = Color(0xFFD97208),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFCC70),
                glowColor = Color(0xFFF59E0B)
            ),
            512 to TileVisualStyle(
                topColor = Color(0xFFFF7A1A),
                bottomColor = Color(0xFFE2490C),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFB476),
                glowColor = Color(0xFFFF6D1C)
            ),
            1024 to TileVisualStyle(
                topColor = Color(0xFF1CC2B0),
                bottomColor = Color(0xFF0C8E86),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFAD064),
                glowColor = Color(0xFF14B8A6)
            ),
            2048 to TileVisualStyle(
                topColor = Color(0xFFF7B529),
                bottomColor = Color(0xFFE55D3C),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFF0B8),
                glowColor = Color(0xFFFFC13B),
                isPrismatic = true
            )
        ),
        superTileStyle = TileVisualStyle(
            topColor = Color(0xFF1E293B),
            bottomColor = Color(0xFF0F172A),
            textColor = Color(0xFFFFE082),
            borderColor = Color(0xFFFFC94D),
            glowColor = Color(0xFFF59E0B),
            isPrismatic = true
        )
    )

    /**
     * World 2: AURORA GLASS
     * Deep Nordic fjord slate with translucent glass cells & bioluminescent polar lights.
     */
    val AuroraGlass = PrismaPalette(
        id = ThemeId.AURORA_GLASS,
        isDark = true,
        backgroundTop = Color(0xFF071824),
        backgroundBottom = Color(0xFF0F293A),
        ambientOrbColors = listOf(
            Color(0xFF2DD4BF),
            Color(0xFF38BDF8),
            Color(0xFF34D399),
            Color(0xFFFBBF24)
        ),
        surfaceCard = Color(0xFF112C3E),
        surfaceCardElevated = Color(0xFF17384E),
        surfaceBorder = Color(0xFF254E68),
        boardSurface = Color(0xFF0D2535),
        boardBorder = Color(0xFF234D66),
        emptyCellColor = Color(0xFF16354A),
        emptyCellBorder = Color(0xFF214A63),
        textPrimary = Color(0xFFEAF7FF),
        textSecondary = Color(0xFF9AC0D6),
        textMuted = Color(0xFF678FA6),
        accentPrimary = Color(0xFF2DD4BF),
        accentSecondary = Color(0xFF38BDF8),
        accentTertiary = Color(0xFFFBBF24),
        feverSpectrum = listOf(
            Color(0xFF2DD4BF),
            Color(0xFF38BDF8),
            Color(0xFF34D399),
            Color(0xFFFBBF24),
            Color(0xFFFB7185)
        ),
        energyColor = Color(0xFF38BDF8),
        frostTint = Color(0xFFBAE6FD),
        frostBorder = Color(0xFFE0F2FE),
        dangerColor = Color(0xFFFB7185),
        successColor = Color(0xFF34D399),
        tileStyles = mapOf(
            2 to TileVisualStyle(
                topColor = Color(0xFF1E445A),
                bottomColor = Color(0xFF163447),
                textColor = Color(0xFFD8F3FF),
                borderColor = Color(0xFF2E5E7A)
            ),
            4 to TileVisualStyle(
                topColor = Color(0xFF1F5D6E),
                bottomColor = Color(0xFF164656),
                textColor = Color(0xFFE2FAFF),
                borderColor = Color(0xFF338196)
            ),
            8 to TileVisualStyle(
                topColor = Color(0xFF159B8C),
                bottomColor = Color(0xFF0E766E),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFF45D1C1)
            ),
            16 to TileVisualStyle(
                topColor = Color(0xFF10B981),
                bottomColor = Color(0xFF058B62),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFF6EE7B7)
            ),
            32 to TileVisualStyle(
                topColor = Color(0xFF0EA5E9),
                bottomColor = Color(0xFF0375B4),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFF7DD3FC)
            ),
            64 to TileVisualStyle(
                topColor = Color(0xFF06B6D4),
                bottomColor = Color(0xFF087F9B),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFA5F3FC),
                glowColor = Color(0xFF22D3EE)
            ),
            128 to TileVisualStyle(
                topColor = Color(0xFFF59E0B),
                bottomColor = Color(0xFFC97206),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFDE68A),
                glowColor = Color(0xFFFBBF24)
            ),
            256 to TileVisualStyle(
                topColor = Color(0xFFF97316),
                bottomColor = Color(0xFFD4520A),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFDBA74),
                glowColor = Color(0xFFFB923C)
            ),
            512 to TileVisualStyle(
                topColor = Color(0xFFFB7185),
                bottomColor = Color(0xFFE11D48),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFDA4AF),
                glowColor = Color(0xFFFB7185)
            ),
            1024 to TileVisualStyle(
                topColor = Color(0xFF34D399),
                bottomColor = Color(0xFF0284C7),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFA7F3D0),
                glowColor = Color(0xFF34D399)
            ),
            2048 to TileVisualStyle(
                topColor = Color(0xFFE0F7FA),
                bottomColor = Color(0xFF38BDF8),
                textColor = Color(0xFF062030),
                borderColor = Color(0xFFFFFFFF),
                glowColor = Color(0xFF7DD3FC),
                isPrismatic = true
            )
        ),
        superTileStyle = TileVisualStyle(
            topColor = Color(0xFFFDE68A),
            bottomColor = Color(0xFF2DD4BF),
            textColor = Color(0xFF062030),
            borderColor = Color(0xFFFFFFFF),
            glowColor = Color(0xFF5EEAD4),
            isPrismatic = true
        )
    )

    /**
     * World 3: KYOTO SAKURA
     * Warm washi cream paper, sumi ink, sakura petals, matcha jade, persimmon & gold leaf.
     */
    val KyotoSakura = PrismaPalette(
        id = ThemeId.KYOTO_SAKURA,
        isDark = false,
        backgroundTop = Color(0xFFFBF6F2),
        backgroundBottom = Color(0xFFF3E9E2),
        ambientOrbColors = listOf(
            Color(0xFFF5A9B8),
            Color(0xFF8FB996),
            Color(0xFFE88D67),
            Color(0xFFD4AF37)
        ),
        surfaceCard = Color(0xFFFFFCFA),
        surfaceCardElevated = Color(0xFFFFFFFF),
        surfaceBorder = Color(0xFFE5D7CE),
        boardSurface = Color(0xFFE6D9D1),
        boardBorder = Color(0xFFD4C2B8),
        emptyCellColor = Color(0xFFD9C9C0),
        emptyCellBorder = Color(0xFFCCB9AE),
        textPrimary = Color(0xFF281F23),
        textSecondary = Color(0xFF6A5960),
        textMuted = Color(0xFF96838A),
        accentPrimary = Color(0xFFD9536F),
        accentSecondary = Color(0xFF5E8C61),
        accentTertiary = Color(0xFFC5962E),
        feverSpectrum = listOf(
            Color(0xFFE05776),
            Color(0xFFD4A237),
            Color(0xFF5E8C61),
            Color(0xFF34568B),
            Color(0xFFE06D44)
        ),
        energyColor = Color(0xFF4F825A),
        frostTint = Color(0xFF93C5FD),
        frostBorder = Color(0xFFDBEAFE),
        dangerColor = Color(0xFFC83737),
        successColor = Color(0xFF4B8456),
        tileStyles = mapOf(
            2 to TileVisualStyle(
                topColor = Color(0xFFFFF8F6),
                bottomColor = Color(0xFFFCE9EC),
                textColor = Color(0xFF47333B),
                borderColor = Color(0xFFF2D5DC)
            ),
            4 to TileVisualStyle(
                topColor = Color(0xFFFBD8E0),
                bottomColor = Color(0xFFF2B8C6),
                textColor = Color(0xFF4B2834),
                borderColor = Color(0xFFEA9FB2)
            ),
            8 to TileVisualStyle(
                topColor = Color(0xFF8EB98D),
                bottomColor = Color(0xFF6B986C),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFB3D4B2)
            ),
            16 to TileVisualStyle(
                topColor = Color(0xFF558866),
                bottomColor = Color(0xFF3A6A4B),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFF80B290)
            ),
            32 to TileVisualStyle(
                topColor = Color(0xFFEB7D55),
                bottomColor = Color(0xFFD25B33),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFF6A587)
            ),
            64 to TileVisualStyle(
                topColor = Color(0xFFD94B68),
                bottomColor = Color(0xFFB52E4D),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFF08098)
            ),
            128 to TileVisualStyle(
                topColor = Color(0xFF3E5E91),
                bottomColor = Color(0xFF28426E),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFF6E8EC0),
                glowColor = Color(0xFF4669A1)
            ),
            256 to TileVisualStyle(
                topColor = Color(0xFFC93A2B),
                bottomColor = Color(0xFF9F2217),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFE86D60),
                glowColor = Color(0xFFD94436)
            ),
            512 to TileVisualStyle(
                topColor = Color(0xFF8C2D49),
                bottomColor = Color(0xFF611930),
                textColor = Color(0xFFFFEED0),
                borderColor = Color(0xFFD6A84E),
                glowColor = Color(0xFF9E3353)
            ),
            1024 to TileVisualStyle(
                topColor = Color(0xFFD9AE44),
                bottomColor = Color(0xFFB1831B),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFF7DC8C),
                glowColor = Color(0xFFD9AE44)
            ),
            2048 to TileVisualStyle(
                topColor = Color(0xFFE7BD4B),
                bottomColor = Color(0xFFC84336),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFF2C2),
                glowColor = Color(0xFFE8B93C),
                isPrismatic = true
            )
        ),
        superTileStyle = TileVisualStyle(
            topColor = Color(0xFF281F23),
            bottomColor = Color(0xFF151013),
            textColor = Color(0xFFF5D06B),
            borderColor = Color(0xFFE5B84B),
            glowColor = Color(0xFFE5B84B),
            isPrismatic = true
        )
    )

    /**
     * World 4: NEON ARCADE
     * Crisp midnight charcoal graphite (zero purple clichés!) with razor-sharp citrus lime,
     * electric cyan, hot coral, laser gold & chrome white.
     */
    val NeonArcade = PrismaPalette(
        id = ThemeId.NEON_ARCADE,
        isDark = true,
        backgroundTop = Color(0xFF0D1117),
        backgroundBottom = Color(0xFF141B24),
        ambientOrbColors = listOf(
            Color(0xFFA3E635),
            Color(0xFF00E5FF),
            Color(0xFFFF4D6D),
            Color(0xFFFFD60A)
        ),
        surfaceCard = Color(0xFF161E29),
        surfaceCardElevated = Color(0xFF1D2736),
        surfaceBorder = Color(0xFF2A384B),
        boardSurface = Color(0xFF131A24),
        boardBorder = Color(0xFF2B3A4E),
        emptyCellColor = Color(0xFF1E2836),
        emptyCellBorder = Color(0xFF2A384B),
        textPrimary = Color(0xFFF4F8FC),
        textSecondary = Color(0xFF9FB0C4),
        textMuted = Color(0xFF6A7D93),
        accentPrimary = Color(0xFFA3E635),
        accentSecondary = Color(0xFF00E5FF),
        accentTertiary = Color(0xFFFF4D6D),
        feverSpectrum = listOf(
            Color(0xFFA3E635),
            Color(0xFF00E5FF),
            Color(0xFFFFD60A),
            Color(0xFFFF4D6D),
            Color(0xFF34D399)
        ),
        energyColor = Color(0xFF00E5FF),
        frostTint = Color(0xFF67E8F9),
        frostBorder = Color(0xFFCFFAFE),
        dangerColor = Color(0xFFFF4D6D),
        successColor = Color(0xFFA3E635),
        tileStyles = mapOf(
            2 to TileVisualStyle(
                topColor = Color(0xFF263344),
                bottomColor = Color(0xFF1C2634),
                textColor = Color(0xFFE6F0FA),
                borderColor = Color(0xFF3A4C64)
            ),
            4 to TileVisualStyle(
                topColor = Color(0xFF244552),
                bottomColor = Color(0xFF18333F),
                textColor = Color(0xFF9EF5FF),
                borderColor = Color(0xFF36748A)
            ),
            8 to TileVisualStyle(
                topColor = Color(0xFF00B8D9),
                bottomColor = Color(0xFF0087A8),
                textColor = Color(0xFF04141D),
                borderColor = Color(0xFF5CEBFF)
            ),
            16 to TileVisualStyle(
                topColor = Color(0xFF84CC16),
                bottomColor = Color(0xFF5EA00C),
                textColor = Color(0xFF0B1702),
                borderColor = Color(0xFFBEF264)
            ),
            32 to TileVisualStyle(
                topColor = Color(0xFF10B981),
                bottomColor = Color(0xFF058A5E),
                textColor = Color(0xFF031911),
                borderColor = Color(0xFF6EE7B7)
            ),
            64 to TileVisualStyle(
                topColor = Color(0xFFFF5E5B),
                bottomColor = Color(0xFFD92B3A),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFF9B99),
                glowColor = Color(0xFFFF4D6D)
            ),
            128 to TileVisualStyle(
                topColor = Color(0xFFFFBE0B),
                bottomColor = Color(0xFFE09200),
                textColor = Color(0xFF1C1300),
                borderColor = Color(0xFFFFE57F),
                glowColor = Color(0xFFFFD60A)
            ),
            256 to TileVisualStyle(
                topColor = Color(0xFFFF7A00),
                bottomColor = Color(0xFFD65100),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFB56B),
                glowColor = Color(0xFFFF8800)
            ),
            512 to TileVisualStyle(
                topColor = Color(0xFFFF2E63),
                bottomColor = Color(0xFFC40F42),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFF80A0),
                glowColor = Color(0xFFFF2E63)
            ),
            1024 to TileVisualStyle(
                topColor = Color(0xFF00F5D4),
                bottomColor = Color(0xFF00BBF9),
                textColor = Color(0xFF051821),
                borderColor = Color(0xFFB3FFF5),
                glowColor = Color(0xFF00F5D4)
            ),
            2048 to TileVisualStyle(
                topColor = Color(0xFFFFFFFF),
                bottomColor = Color(0xFFDDE7F2),
                textColor = Color(0xFF0D1117),
                borderColor = Color(0xFFA3E635),
                glowColor = Color(0xFF00E5FF),
                isPrismatic = true
            )
        ),
        superTileStyle = TileVisualStyle(
            topColor = Color(0xFFFFEA00),
            bottomColor = Color(0xFF00E5FF),
            textColor = Color(0xFF0D1117),
            borderColor = Color(0xFFFFFFFF),
            glowColor = Color(0xFFA3E635),
            isPrismatic = true
        )
    )

    /**
     * World 5: HIGH CONTRAST (Okabe-Ito colorblind-safe + unique geometric tile watermarks)
     * Designed for maximum legibility across deuteranopia, protanopia, tritanopia & low vision.
     */
    val HighContrast = PrismaPalette(
        id = ThemeId.HIGH_CONTRAST,
        isDark = false,
        backgroundTop = Color(0xFFFAF9F5),
        backgroundBottom = Color(0xFFF0EEE6),
        ambientOrbColors = listOf(
            Color(0xFF56B4E9),
            Color(0xFFE69F00),
            Color(0xFF009E73),
            Color(0xFFD55E00)
        ),
        surfaceCard = Color(0xFFFFFFFF),
        surfaceCardElevated = Color(0xFFFFFFFF),
        surfaceBorder = Color(0xFF1F2937),
        boardSurface = Color(0xFF1F242B),
        boardBorder = Color(0xFF0B0E11),
        emptyCellColor = Color(0xFF353D47),
        emptyCellBorder = Color(0xFF4B5563),
        textPrimary = Color(0xFF0B0E11),
        textSecondary = Color(0xFF333C48),
        textMuted = Color(0xFF55606E),
        accentPrimary = Color(0xFF0072B2),
        accentSecondary = Color(0xFFD55E00),
        accentTertiary = Color(0xFF009E73),
        feverSpectrum = listOf(
            Color(0xFF0072B2),
            Color(0xFFE69F00),
            Color(0xFF009E73),
            Color(0xFFD55E00),
            Color(0xFFCC79A7)
        ),
        energyColor = Color(0xFF0072B2),
        frostTint = Color(0xFF56B4E9),
        frostBorder = Color(0xFFFFFFFF),
        dangerColor = Color(0xFFD55E00),
        successColor = Color(0xFF009E73),
        highContrastWatermarks = true,
        tileStyles = mapOf(
            2 to TileVisualStyle(
                topColor = Color(0xFFFFFFFF),
                bottomColor = Color(0xFFF1F5F9),
                textColor = Color(0xFF0B0E11),
                borderColor = Color(0xFF0B0E11),
                watermark = TileWatermarkPattern.DOTS
            ),
            4 to TileVisualStyle(
                topColor = Color(0xFFF5E663),
                bottomColor = Color(0xFFE8D43A),
                textColor = Color(0xFF0B0E11),
                borderColor = Color(0xFF0B0E11),
                watermark = TileWatermarkPattern.DIAGONAL_STRIPES
            ),
            8 to TileVisualStyle(
                topColor = Color(0xFF56B4E9),
                bottomColor = Color(0xFF3CA0DA),
                textColor = Color(0xFF0B0E11),
                borderColor = Color(0xFF0B0E11),
                watermark = TileWatermarkPattern.CHEVRON
            ),
            16 to TileVisualStyle(
                topColor = Color(0xFFE69F00),
                bottomColor = Color(0xFFCE8A00),
                textColor = Color(0xFF0B0E11),
                borderColor = Color(0xFF0B0E11),
                watermark = TileWatermarkPattern.DIAMOND
            ),
            32 to TileVisualStyle(
                topColor = Color(0xFF009E73),
                bottomColor = Color(0xFF00805D),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFFFFF),
                watermark = TileWatermarkPattern.CROSSHATCH
            ),
            64 to TileVisualStyle(
                topColor = Color(0xFFD55E00),
                bottomColor = Color(0xFFB34C00),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFFFFF),
                watermark = TileWatermarkPattern.CONCENTRIC_RINGS
            ),
            128 to TileVisualStyle(
                topColor = Color(0xFF0072B2),
                bottomColor = Color(0xFF005A8E),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFFFFFFF),
                glowColor = Color(0xFF56B4E9),
                watermark = TileWatermarkPattern.HEXAGON
            ),
            256 to TileVisualStyle(
                topColor = Color(0xFFCC79A7),
                bottomColor = Color(0xFFB05D8B),
                textColor = Color(0xFF0B0E11),
                borderColor = Color(0xFF0B0E11),
                glowColor = Color(0xFFCC79A7),
                watermark = TileWatermarkPattern.WAVES
            ),
            512 to TileVisualStyle(
                topColor = Color(0xFF111827),
                bottomColor = Color(0xFF030712),
                textColor = Color(0xFFF5E663),
                borderColor = Color(0xFFF5E663),
                glowColor = Color(0xFFE69F00),
                watermark = TileWatermarkPattern.STARBURST
            ),
            1024 to TileVisualStyle(
                topColor = Color(0xFF004D40),
                bottomColor = Color(0xFF00332A),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFF56B4E9),
                glowColor = Color(0xFF009E73),
                watermark = TileWatermarkPattern.DIAMOND
            ),
            2048 to TileVisualStyle(
                topColor = Color(0xFF000000),
                bottomColor = Color(0xFF1E293B),
                textColor = Color(0xFFFFFFFF),
                borderColor = Color(0xFFE69F00),
                glowColor = Color(0xFFE69F00),
                isPrismatic = true,
                watermark = TileWatermarkPattern.PRISM_CROWN
            )
        ),
        superTileStyle = TileVisualStyle(
            topColor = Color(0xFF000000),
            bottomColor = Color(0xFF003B5C),
            textColor = Color(0xFFF5E663),
            borderColor = Color(0xFFFFFFFF),
            glowColor = Color(0xFF56B4E9),
            isPrismatic = true,
            watermark = TileWatermarkPattern.PRISM_CROWN
        )
    )

    /**
     * Bundled geometric-rounded display font family (Fredoka, SIL OFL 1.1).
     * Gives PRISMA 2048 headlines, HUD scores, buttons, and tiles unmistakable boutique charm.
     */
    val displayFontFamily: FontFamily by lazy {
        FontFamily(
            Font(R.font.fredoka_regular, FontWeight.Normal),
            Font(R.font.fredoka_medium, FontWeight.Medium),
            Font(R.font.fredoka_semibold, FontWeight.SemiBold),
            Font(R.font.fredoka_bold, FontWeight.Bold),
            Font(R.font.fredoka_bold, FontWeight.ExtraBold),
            Font(R.font.fredoka_bold, FontWeight.Black)
        )
    }

    fun paletteFor(themeId: ThemeId): PrismaPalette = when (themeId) {
        ThemeId.CORAL_SUN -> CoralSun
        ThemeId.AURORA_GLASS -> AuroraGlass
        ThemeId.KYOTO_SAKURA -> KyotoSakura
        ThemeId.NEON_ARCADE -> NeonArcade
        ThemeId.HIGH_CONTRAST -> HighContrast
    }
}

val LocalPrismaPalette = staticCompositionLocalOf { PrismaThemes.CoralSun }

private val PrismaTypography: Typography by lazy {
    val display = PrismaThemes.displayFontFamily
    Typography(
        displayLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Black,
            fontSize = 36.sp,
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            letterSpacing = (-0.2).sp
        ),
        titleLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.3.sp
        ),
        labelSmall = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.45.sp
        )
    )
}

private fun PrismaPalette.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = accentPrimary,
            onPrimary = Color(0xFF08141E),
            secondary = accentSecondary,
            onSecondary = Color(0xFF08141E),
            tertiary = accentTertiary,
            background = backgroundTop,
            onBackground = textPrimary,
            surface = surfaceCard,
            onSurface = textPrimary,
            surfaceVariant = surfaceCardElevated,
            onSurfaceVariant = textSecondary,
            outline = surfaceBorder,
            error = dangerColor
        )
    } else {
        lightColorScheme(
            primary = accentPrimary,
            onPrimary = Color.White,
            secondary = accentSecondary,
            onSecondary = Color.White,
            tertiary = accentTertiary,
            background = backgroundTop,
            onBackground = textPrimary,
            surface = surfaceCard,
            onSurface = textPrimary,
            surfaceVariant = surfaceCardElevated,
            onSurfaceVariant = textSecondary,
            outline = surfaceBorder,
            error = dangerColor
        )
    }
}

@Composable
fun PrismaTheme(
    themeId: ThemeId,
    content: @Composable () -> Unit
) {
    val palette = PrismaThemes.paletteFor(themeId)
    CompositionLocalProvider(LocalPrismaPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toMaterialColorScheme(),
            typography = PrismaTypography,
            content = content
        )
    }
}
