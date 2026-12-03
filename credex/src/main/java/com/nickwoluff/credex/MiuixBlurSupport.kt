package com.nickwoluff.credex

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur

/** 隔离仅支持 API 33 的 Miuix 模糊实现，避免旧版 Android 加载相关类。 */
@Composable
fun rememberMiuixBlurBackdrop(backgroundColor: Color = Color.Unspecified): Backdrop? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Api33MiuixBlur.rememberBackdrop(backgroundColor)
    } else {
        null
    }

fun Modifier.miuixBackdropCapture(backdrop: Backdrop?): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdrop is LayerBackdrop) {
        Api33MiuixBlur.run { this@miuixBackdropCapture.capture(backdrop) }
    } else {
        this
    }

fun Modifier.miuixBackdropBlur(
    backdrop: Backdrop?,
    shape: Shape,
    blurRadius: Float,
    enabled: Boolean,
): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && enabled && backdrop is LayerBackdrop) {
        Api33MiuixBlur.run { this@miuixBackdropBlur.blur(backdrop, shape, blurRadius) }
    } else {
        this
    }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object Api33MiuixBlur {
    @Composable
    fun rememberBackdrop(backgroundColor: Color): LayerBackdrop =
        rememberLayerBackdrop(backgroundColor = backgroundColor)

    fun Modifier.capture(backdrop: LayerBackdrop): Modifier = layerBackdrop(backdrop)

    fun Modifier.blur(backdrop: LayerBackdrop, shape: Shape, blurRadius: Float): Modifier = textureBlur(
        backdrop = backdrop,
        shape = shape,
        blurRadius = blurRadius,
    )
}
