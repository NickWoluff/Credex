package com.nickwoluff.credex

import android.content.Context
import androidx.core.content.edit

/** Stores user-controlled launcher-widget card dimensions. */
internal object WidgetHeightPreferences {
    private const val PREFS = "quota_widget_height"
    private const val CUSTOM_HEIGHT_INPUT = "custom_height_input"
    private const val VERTICAL_OFFSET_DP = "vertical_offset_dp"
    const val DEFAULT_HEIGHT_DP = 145
    const val MIN_HEIGHT_DP = 48
    const val MAX_HEIGHT_DP = 1_000
    const val DEFAULT_CORNER_RADIUS_DP = 24
    const val DEFAULT_VERTICAL_OFFSET_DP = 0
    const val MIN_VERTICAL_OFFSET_DP = -10
    const val MAX_VERTICAL_OFFSET_DP = 10

    fun customInput(context: Context): String =
        preferences(context).getString(CUSTOM_HEIGHT_INPUT, "").orEmpty()

    fun preferredHeightDp(context: Context): Int =
        heightFromInput(customInput(context))

    /** Reads the mirrored height before the credential-protected storage is unlocked. */
    fun bootPreferredHeightDp(context: Context): Int =
        heightFromInput(devicePreferences(context).getString(CUSTOM_HEIGHT_INPUT, "").orEmpty())

    fun setCustomInput(context: Context, input: String) {
        val storedValue = if (input.isBlank()) null else input.trim()
        preferences(context).edit {
            if (storedValue == null) remove(CUSTOM_HEIGHT_INPUT)
            else putString(CUSTOM_HEIGHT_INPUT, storedValue)
        }
        devicePreferences(context).edit {
            if (storedValue == null) remove(CUSTOM_HEIGHT_INPUT)
            else putString(CUSTOM_HEIGHT_INPUT, storedValue)
        }
    }

    fun verticalOffsetDp(context: Context): Int =
        preferences(context).getInt(VERTICAL_OFFSET_DP, DEFAULT_VERTICAL_OFFSET_DP)
            .coerceIn(MIN_VERTICAL_OFFSET_DP, MAX_VERTICAL_OFFSET_DP)

    fun setVerticalOffsetDp(context: Context, value: Int) {
        preferences(context).edit {
            putInt(VERTICAL_OFFSET_DP, value.coerceIn(MIN_VERTICAL_OFFSET_DP, MAX_VERTICAL_OFFSET_DP))
        }
    }

    /** Clears values that were temporarily entered but cannot be applied safely. */
    fun sanitizeCustomInputs(context: Context) {
        val preferences = preferences(context)
        preferences.edit {
            if (preferences.getString(CUSTOM_HEIGHT_INPUT, "").orEmpty().toIntOrNull()?.let(::isValidHeight) != true) {
                remove(CUSTOM_HEIGHT_INPUT)
            }
            remove("custom_corner_radius_input")
        }
        syncToDeviceProtected(context)
    }

    fun syncToDeviceProtected(context: Context) {
        val storedValue = customInput(context).takeIf(String::isNotBlank)
        devicePreferences(context).edit {
            if (storedValue == null) remove(CUSTOM_HEIGHT_INPUT)
            else putString(CUSTOM_HEIGHT_INPUT, storedValue)
        }
    }

    private fun isValidHeight(value: Int): Boolean = value in MIN_HEIGHT_DP..MAX_HEIGHT_DP

    private fun heightFromInput(input: String): Int =
        input.trim().toIntOrNull()?.takeIf(::isValidHeight) ?: DEFAULT_HEIGHT_DP

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun devicePreferences(context: Context) =
        context.createDeviceProtectedStorageContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
