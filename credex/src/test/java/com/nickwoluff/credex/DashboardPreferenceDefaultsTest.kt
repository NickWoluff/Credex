package com.nickwoluff.credex

import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardPreferenceDefaultsTest {
    @Test
    fun freshInstallDefaultsToMiuixSoftGlass() {
        assertEquals(UiStyle.MIUIX, DashboardPreferences.defaultUiStyle)
        assertEquals(
            MiuixMaterialStyle.SOFT_GLASS,
            DashboardPreferences.defaultMiuixMaterialStyle,
        )
    }
}
