package dev.catalog.tests

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue

internal class Menu(private val device: UiDevice) {
    private val button = By.res(DemoApp.PACKAGE, "menuIV").desc("View menu")
    private val drawer = By.res(DemoApp.PACKAGE, "menuRV")
    private val item = By.res(DemoApp.PACKAGE, "itemTV")
    private val loginItem = By.copy(item).desc("Login Menu Item").text("Log In")
    private val logoutItem = By.copy(item).desc("Logout Menu Item").text("Log Out")

    fun openLogin() {
        open()
        assertTrue(
            "Log In item in menu, visible items: ${itemTexts()}",
            device.wait(Until.hasObject(loginItem), 5_000)
        )
        device.findObject(loginItem).click()
    }

    fun assertLoggedIn() {
        open()
        assertTrue(
            "Expected Log Out item after login, visible items: ${itemTexts()}",
            device.wait(Until.hasObject(logoutItem), 5_000)
        )
    }

    fun open() {
        assertTrue("Menu button", device.wait(Until.hasObject(button), 5_000))
        device.findObject(button).click()
        assertTrue("Menu drawer did not open", device.wait(Until.hasObject(drawer), 5_000))
    }

    private fun itemTexts() = device.findObjects(item).map { it.text }
}
