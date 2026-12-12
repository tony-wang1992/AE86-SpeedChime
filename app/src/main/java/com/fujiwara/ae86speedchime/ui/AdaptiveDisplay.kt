package com.fujiwara.ae86speedchime.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kotlin.math.min
import kotlin.math.roundToInt

@Immutable
data class AdaptiveDisplayMetrics(
    val windowWidthPx: Int = 1920,
    val windowHeightPx: Int = 1080,
    val originalDensity: Float = 1f,
    val adaptedDensity: Float = 1f,
    val scaleMultiplier: Float = 1f,
    val logicalWidthDp: Float = 920f,
    val logicalHeightDp: Float = 460f,
    val isUltraWide: Boolean = false
)

val LocalAdaptiveDisplay = staticCompositionLocalOf { AdaptiveDisplayMetrics() }

/**
 * Automatically detects the actual usable window pixel resolution (after car system status bar
 * and bottom HVAC dock) and overrides [LocalDensity] so all dp, sp, icons, sliders, borders,
 * and Canvas drawings scale proportionally to fill any automotive head-unit display cleanly:
 * - 1280x720, 1920x720, 1920x1080, 2560x1440, 2560x1600, 2880x1080, 3840x2160, etc.
 */
@Composable
fun ProvideAdaptiveCarDensity(
    designWidthDp: Float = 880f,
    designHeightDp: Float = 460f,
    content: @Composable () -> Unit
) {
    val baseDensity = LocalDensity.current
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(baseDensity) { maxWidth.toPx() }
        val heightPx = with(baseDensity) { maxHeight.toPx() }

        val (adaptedDensity, metrics) = remember(widthPx, heightPx, baseDensity.density, baseDensity.fontScale) {
            if (widthPx > 0f && heightPx > 0f) {
                val scaleW = widthPx / designWidthDp
                val scaleH = heightPx / designHeightDp
                val targetDensity = min(scaleW, scaleH).coerceIn(0.85f, 4.5f)
                val targetFontScale = baseDensity.fontScale.coerceIn(0.95f, 1.12f)
                val logicalW = widthPx / targetDensity
                val logicalH = heightPx / targetDensity
                val aspect = widthPx / heightPx

                val densityObj = Density(
                    density = targetDensity,
                    fontScale = targetFontScale
                )
                val displayMetrics = AdaptiveDisplayMetrics(
                    windowWidthPx = widthPx.roundToInt(),
                    windowHeightPx = heightPx.roundToInt(),
                    originalDensity = baseDensity.density,
                    adaptedDensity = targetDensity,
                    scaleMultiplier = targetDensity / baseDensity.density.coerceAtLeast(0.1f),
                    logicalWidthDp = logicalW,
                    logicalHeightDp = logicalH,
                    isUltraWide = aspect >= 2.35f
                )
                densityObj to displayMetrics
            } else {
                baseDensity to AdaptiveDisplayMetrics(
                    originalDensity = baseDensity.density,
                    adaptedDensity = baseDensity.density
                )
            }
        }

        CompositionLocalProvider(
            LocalDensity provides adaptedDensity,
            LocalAdaptiveDisplay provides metrics
        ) {
            content()
        }
    }
}
