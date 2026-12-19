package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class CheckoutCompleteScreen(private val device: UiDevice) {
    private val title = By.res(DemoApp.PACKAGE, "completeTV").text("Checkout Complete")
    private val thanks = By.res(DemoApp.PACKAGE, "thankYouTV").text("Thank you for your order")
    private val shopping = By.res(DemoApp.PACKAGE, "shoopingBt").text("Continue Shopping")

    fun assertShown() {
        val shown = device.wait(Until.hasObject(title), 10_000)
        assertTrue(
            "Order confirmation did not appear, visible titles: ${device.findObjects(By.copy(title)).map { it.text }}",
            shown
        )
        val titles = device.findObjects(title)
        assertEquals(
            "Exactly one confirmation title, expected: 1, actual: ${titles.map { it.text }}",
            1,
            titles.size
        )
        assertTrue("Thank you message did not appear", device.wait(Until.hasObject(thanks), 5_000))
        val messages = device.findObjects(thanks)
        assertEquals(
            "Exactly one thank you message, expected: 1, actual: ${messages.map { it.text }}",
            1,
            messages.size
        )
        assertTrue("Continue Shopping button did not appear", device.wait(Until.hasObject(shopping), 5_000))
        val buttons = device.findObjects(shopping)
        assertEquals(
            "Exactly one Continue Shopping button, expected: 1, actual: ${buttons.map { it.text }}",
            1,
            buttons.size
        )
    }
}
