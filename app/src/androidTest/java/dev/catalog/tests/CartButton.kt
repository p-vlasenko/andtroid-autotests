package dev.catalog.tests

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class CartButton(private val device: UiDevice) {
    private val button = By.res(DemoApp.PACKAGE, "cartRL").desc("View cart")
    private val badge = By.res(DemoApp.PACKAGE, "cartTV")

    fun open() {
        button().click()
    }

    fun assertBadge(count: Int) {
        val expected = By.copy(badge).text(count.toString())
        assertTrue(
            "Cart badge did not show $count, visible: ${device.findObjects(badge).map { it.text }}",
            device.wait(Until.hasObject(expected), 5_000)
        )
        val badges = device.findObjects(expected)
        assertEquals(
            "Exactly one cart badge with $count, expected: 1, actual: ${badges.map { it.text }}",
            1,
            badges.size
        )
    }

    fun assertBadgeHidden() {
        assertTrue(
            "Cart badge did not disappear, visible: ${device.findObjects(badge).map { it.text }}",
            device.wait(Until.gone(badge), 5_000)
        )
    }

    private fun button(): UiObject2 {
        assertTrue("Cart button did not appear", device.wait(Until.hasObject(button), 5_000))
        val buttons = device.findObjects(button)
        assertEquals(
            "Exactly one cart button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
            1,
            buttons.size
        )
        return buttons.single()
    }
}
