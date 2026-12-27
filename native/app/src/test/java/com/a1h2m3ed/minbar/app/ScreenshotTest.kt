package com.a1h2m3ed.minbar.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.a1h2m3ed.minbar.app.ui.HomeScreen
import com.a1h2m3ed.minbar.app.ui.MinbarTheme
import com.a1h2m3ed.minbar.app.ui.SheikhScreen
import org.junit.Rule
import org.junit.Test

class ScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig(
            screenHeight = 915,
            screenWidth = 412,
            xdpi = 420,
            ydpi = 420,
            density = 480,
            softButtons = false,
            fontScale = 1.0f
        ),
        theme = "android:Theme.Material.NoActionBar"
    )

    @Test
    fun home() {
        paparazzi.snapshot {
            MinbarTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeScreen(onOpenSheikhs = {}, onOpenSermons = {})
                }
            }
        }
    }

    @Test
    fun sheikhPage() {
        paparazzi.snapshot {
            MinbarTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SheikhScreen(index = 0, onBack = {})
                }
            }
        }
    }
}
