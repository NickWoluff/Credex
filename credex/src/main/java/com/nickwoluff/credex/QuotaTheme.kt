package com.nickwoluff.credex

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.dynamiccolor.ColorSpec.SpecVersion
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.ThemeController

object QuotaColors {
    val Success = Color(0xFF10A37F)
    val Warning = Color(0xFFC77A10)
    val Error = Color(0xFFD34C43)
}

// 这里的值对应 Miuix 官方 Colors.lightColorScheme()/darkColorScheme() 默认值。
// 项目仍使用 Material 组件承载现有页面，因此将同一套 Miuix 语义色映射到 Material roles。
private val MiuixLightScheme = lightColorScheme(
    primary = Color(0xFF3482FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5D9BFF),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFE6E6E6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0F0F0),
    onSecondaryContainer = Color(0xFFA9A9A9),
    tertiary = Color(0xFF3482FF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEAF2FF),
    onTertiaryContainer = Color(0xFF3482FF),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF7F7F7),
    onSurface = Color.Black,
    surfaceVariant = Color.White,
    onSurfaceVariant = Color(0xFF8C93B0),
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    surfaceContainerLowest = Color.White,
    surfaceDim = Color(0xFFE8E8E8),
    surfaceBright = Color.White,
    outline = Color(0xFFD9D9D9),
    outlineVariant = Color(0xFFE0E0E0),
    error = Color(0xFFE94634),
    onError = Color.White,
    errorContainer = Color(0xFFFDF6F4),
    onErrorContainer = Color(0xFF410002),
)

private val MiuixDarkScheme = darkColorScheme(
    primary = Color(0xFF277AF7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF338FE4),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF505050),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF434343),
    onSecondaryContainer = Color(0xFF7C7C7C),
    tertiary = Color(0xFF4788FF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2B3B54),
    onTertiaryContainer = Color(0xFF4788FF),
    background = Color(0xFF242424),
    onBackground = Color(0xE6FFFFFF),
    surface = Color.Black,
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFF787E96),
    surfaceContainer = Color(0xFF242424),
    surfaceContainerLow = Color(0xFF242424),
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = Color(0xFF2D2D2D),
    surfaceContainerLowest = Color(0xFF242424),
    surfaceDim = Color(0xFF242424),
    surfaceBright = Color(0xFF2D2D2D),
    outline = Color(0xFF404040),
    outlineVariant = Color(0xFF393939),
    error = Color(0xFFF12522),
    onError = Color.White,
    errorContainer = Color(0xFF2E0603),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun CredexTheme(
    style: UiStyle = DashboardPreferences.defaultUiStyle,
    dynamicColor: Boolean = true,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    materialAccent: MaterialAccent = MaterialAccent.BLUE,
    materialPaletteStyle: MaterialPaletteStyle = MaterialPaletteStyle.TONAL_SPOT,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    if (style == UiStyle.MATERIAL) {
        val colorScheme = when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                remember(context, dark, materialPaletteStyle) {
                    dynamicMaterialColorScheme(context, materialPaletteStyle, dark)
                }
            }
            else -> remember(dark, materialAccent, materialPaletteStyle) {
                customMaterialColorScheme(materialAccent, materialPaletteStyle, dark)
            }
        }
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    } else {
        // MaterialTheme 仅为尚未迁移的余额业务控件提供兼容颜色；将 MiuixTheme
        // 放在内层，确保其按压遮罩和过滚动反馈不会被 Material 的水波纹覆盖。
        val miuixMode = when (themeMode) {
            ThemeMode.SYSTEM -> ColorSchemeMode.System
            ThemeMode.LIGHT -> ColorSchemeMode.Light
            ThemeMode.DARK -> ColorSchemeMode.Dark
        }
        val controller = remember(miuixMode) { ThemeController(miuixMode) }
        MaterialTheme(
            colorScheme = if (dark) MiuixDarkScheme else MiuixLightScheme,
        ) {
            MiuixTheme(controller = controller, content = content)
        }
    }
}

private fun customMaterialColorScheme(
    accent: MaterialAccent,
    paletteStyle: MaterialPaletteStyle,
    dark: Boolean,
) = generatedMaterialColorScheme(
    sourceArgb = when (accent) {
            MaterialAccent.BLUE -> 0xFF386AFA.toInt()
            MaterialAccent.PURPLE -> 0xFF7B57D1.toInt()
            MaterialAccent.GREEN -> 0xFF0F7B5B.toInt()
            MaterialAccent.ORANGE -> 0xFF9A5A00.toInt()
            MaterialAccent.RED -> 0xFFB3261E.toInt()
        },
    paletteStyle = paletteStyle,
    dark = dark,
)

@RequiresApi(Build.VERSION_CODES.S)
private fun dynamicMaterialColorScheme(
    context: android.content.Context,
    paletteStyle: MaterialPaletteStyle,
    dark: Boolean,
): androidx.compose.material3.ColorScheme {
    val sourceArgb = context.getColor(android.R.color.system_accent1_500)
    return generatedMaterialColorScheme(sourceArgb, paletteStyle, dark)
}

private fun generatedMaterialColorScheme(
    sourceArgb: Int,
    paletteStyle: MaterialPaletteStyle,
    dark: Boolean,
): androidx.compose.material3.ColorScheme {
    val source = Hct.fromInt(sourceArgb)
    // 沿用之前的 Material 配色规范，避免库的默认规范变化影响现有配色。
    val specVersion = SpecVersion.SPEC_2021
    val scheme = when (paletteStyle) {
        MaterialPaletteStyle.TONAL_SPOT -> SchemeTonalSpot(source, dark, 0.0, specVersion)
        MaterialPaletteStyle.VIBRANT -> SchemeVibrant(source, dark, 0.0, specVersion)
        MaterialPaletteStyle.EXPRESSIVE -> SchemeExpressive(source, dark, 0.0, specVersion)
        MaterialPaletteStyle.NEUTRAL -> SchemeNeutral(source, dark, 0.0, specVersion)
    }
    return (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = Color(scheme.primary),
        onPrimary = Color(scheme.onPrimary),
        primaryContainer = Color(scheme.primaryContainer),
        onPrimaryContainer = Color(scheme.onPrimaryContainer),
        inversePrimary = Color(scheme.inversePrimary),
        secondary = Color(scheme.secondary),
        onSecondary = Color(scheme.onSecondary),
        secondaryContainer = Color(scheme.secondaryContainer),
        onSecondaryContainer = Color(scheme.onSecondaryContainer),
        tertiary = Color(scheme.tertiary),
        onTertiary = Color(scheme.onTertiary),
        tertiaryContainer = Color(scheme.tertiaryContainer),
        onTertiaryContainer = Color(scheme.onTertiaryContainer),
        background = Color(scheme.background),
        onBackground = Color(scheme.onBackground),
        surface = Color(scheme.surface),
        onSurface = Color(scheme.onSurface),
        surfaceVariant = Color(scheme.surfaceVariant),
        onSurfaceVariant = Color(scheme.onSurfaceVariant),
        surfaceTint = Color(scheme.surfaceTint),
        inverseSurface = Color(scheme.inverseSurface),
        inverseOnSurface = Color(scheme.inverseOnSurface),
        error = Color(scheme.error),
        onError = Color(scheme.onError),
        errorContainer = Color(scheme.errorContainer),
        // 沿用旧版 Material Components 的浅色错误容器文字颜色。
        onErrorContainer = if (dark) Color(scheme.onErrorContainer) else Color(0xFF93000A),
        outline = Color(scheme.outline),
        outlineVariant = Color(scheme.outlineVariant),
        scrim = Color(scheme.scrim),
        surfaceBright = Color(scheme.surfaceBright),
        surfaceContainer = Color(scheme.surfaceContainer),
        surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
        surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
        surfaceContainerLow = Color(scheme.surfaceContainerLow),
        surfaceContainerLowest = Color(scheme.surfaceContainerLowest),
        surfaceDim = Color(scheme.surfaceDim),
    )
}
