package dev.catalog.components

import android.graphics.Color
import android.graphics.Rect
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import kotlin.math.roundToInt

internal fun UiDevice.swatchColor(bounds: Rect, what: String): Int {
    waitForIdle(2_000)
    val screen = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
    checkNotNull(screen) { "Could not capture the screen for $what" }
    try {
        check(screen.width == displayWidth && screen.height == displayHeight) {
            "Screen capture ${screen.width}x${screen.height} does not match " +
                "display ${displayWidth}x${displayHeight} for $what"
        }
        val x = bounds.exactCenterX().roundToInt().coerceIn(0, displayWidth - 1)
        val y = bounds.exactCenterY().roundToInt().coerceIn(0, displayHeight - 1)
        return screen.getPixel(x, y)
    } finally {
        screen.recycle()
    }
}

internal fun rgba(pixel: Int) =
    "rgba(${Color.red(pixel)}, ${Color.green(pixel)}, ${Color.blue(pixel)}, ${Color.alpha(pixel)})"
