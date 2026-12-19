package com.zhousl.aether.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import com.zhousl.aether.data.AppThemeStyle
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.LocalDisplayCutoutFixEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

val LocalAetherMiuixEnabled = compositionLocalOf { false }
val LocalAetherBackdrop = compositionLocalOf<LayerBackdrop?> { null }
val LocalAetherContentScrolled = compositionLocalOf { false }
private val LocalAetherBlurEnabled = compositionLocalOf { false }

@Composable
fun AetherMiuixTheme(
    themeStyle: AppThemeStyle,
    darkTheme: Boolean,
    increasedContrast: Boolean,
    content: @Composable () -> Unit,
) {
    val miuixEnabled = themeStyle == AppThemeStyle.Miuix
    val inheritedColors = MaterialTheme.colorScheme
    val inheritedIndication = LocalIndication.current
    val inheritedOverscroll = LocalOverscrollFactory.current
    val palette = remember(darkTheme, increasedContrast) { miuixAetherPalette(darkTheme, increasedContrast) }
    val colors =
        remember(darkTheme, palette) {
            (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
                primary = palette.primary,
                onPrimary = palette.onPrimary,
                onSurface = palette.onSurface,
                onSurfaceVariantSummary = palette.onSurfaceVariant,
                outline = palette.outline,
            )
        }
    // Keep the content at one composition position so switching themes preserves active sessions.
    CompositionLocalProvider(
        LocalAetherMiuixEnabled provides miuixEnabled,
        LocalDisplayCutoutFixEnabled provides miuixEnabled,
        LocalAetherBlurEnabled provides (miuixEnabled && !increasedContrast && isRuntimeShaderSupported()),
    ) {
        MiuixTheme(colors = colors) {
            val indication = if (miuixEnabled) LocalIndication.current else inheritedIndication
            val overscroll = if (miuixEnabled) LocalOverscrollFactory.current else inheritedOverscroll
            MaterialTheme(colorScheme = if (miuixEnabled) inheritedColors.withMiuixPalette(palette) else inheritedColors) {
                CompositionLocalProvider(LocalIndication provides indication, LocalOverscrollFactory provides overscroll) {
                    content()
                }
            }
        }
    }
}

private fun ColorScheme.withMiuixPalette(palette: AetherPalette): ColorScheme =
    copy(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        background = palette.background,
        onBackground = palette.onSurface,
        surface = palette.surface,
        surfaceVariant = palette.surfaceVariant,
        surfaceContainerHighest = palette.surfaceHigher,
        onSurface = palette.onSurface,
        onSurfaceVariant = palette.onSurfaceVariant,
        outline = palette.outline,
        error = palette.error,
    )

@Composable
fun rememberAetherBackdrop(background: Color): LayerBackdrop? =
    if (LocalAetherBlurEnabled.current) rememberLayerBackdrop(backgroundColor = background) else null

@Composable
fun Modifier.aetherMiuixSurface(
    color: Color,
    cornerRadius: Dp,
): Modifier {
    if (!LocalAetherMiuixEnabled.current) return clip(RoundedCornerShape(cornerRadius)).background(color)
    val shape = GlassShape(cornerRadius)
    val darkTheme = MiuixTheme.colorScheme.background.luminance() < 0.5f
    return glassPanel(
        backdrop = LocalAetherBackdrop.current,
        shape = shape,
        material = GlassMaterials.puredThinGlass(darkTheme),
        stroke = GlassEdgeStrokes.forTheme(darkTheme),
        shading = false,
        fallback = Modifier.background(color, shape).clip(shape),
    )
}

internal fun miuixAetherPalette(
    darkTheme: Boolean,
    increasedContrast: Boolean,
): AetherPalette {
    val colors = if (darkTheme) darkColorScheme() else lightColorScheme()
    val base = if (darkTheme) DarkAetherPalette else LightAetherPalette
    val contrast = if (darkTheme) DarkHighContrastAetherPalette else LightHighContrastAetherPalette
    return base.copy(
        background = colors.surface,
        backgroundGradientTop = colors.surface,
        settingsBackground = colors.surface,
        sidebarBackground = colors.surface,
        sidebarControl = colors.surfaceContainerHigh,
        settingsIcon = colors.onSurface,
        surface = colors.background,
        surfaceHigh = colors.surfaceContainerHigh,
        surfaceHigher = colors.surfaceContainerHighest,
        surfaceVariant = colors.surfaceVariant,
        onSurface = if (increasedContrast) contrast.onSurface else colors.onSurface,
        onSurfaceVariant = if (increasedContrast) contrast.onSurfaceVariant else colors.onSurfaceVariantSummary,
        outline = if (increasedContrast) contrast.outline else colors.outline,
        primary = if (increasedContrast) contrast.primary else colors.primary,
        onPrimary = if (increasedContrast) contrast.onPrimary else colors.onPrimary,
        primaryContainer = colors.tertiaryContainer,
        onPrimaryContainer = colors.onTertiaryContainer,
        messageBubble = colors.tertiaryContainer,
        error = colors.error,
    )
}
