package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class MenuScreen(private val device: UiDevice) {
    private val button = By.res(DemoApp.PACKAGE, "menuIV").desc("View menu")
    private val drawer = By.res(DemoApp.PACKAGE, "menuRV")
    private val item = By.res(DemoApp.PACKAGE, "itemTV")
    private val loginItem = By.copy(item).desc("Login Menu Item").text("Log In")
    private val logoutItem = By.copy(item).desc("Logout Menu Item").text("Log Out")

    fun openLogin() {
        open()
        singleItem(loginItem, "Log In item in menu").click()
    }

    fun assertLoggedIn() {
        open()
        singleItem(logoutItem, "Log Out item after login")
    }

    private fun open() {
        assertTrue("Menu button did not appear", device.wait(Until.hasObject(button), 5_000))
        val buttons = device.findObjects(button)
        assertEquals(
            "Exactly one menu button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
            1,
            buttons.size
        )
        buttons.single().click()
        assertTrue("Menu drawer did not open", device.wait(Until.hasObject(drawer), 5_000))
        drawerView()
    }

    private fun singleItem(selector: BySelector, what: String): UiObject2 {
        assertTrue(
            "$what did not appear in the menu",
            device.wait(Until.hasObject(By.copy(drawer).hasDescendant(selector)), 5_000)
        )
        val options = drawerView().findObjects(selector)
        assertEquals(
            "Exactly one $what, expected: 1, actual: ${options.map { it.text }}",
            1,
            options.size
        )
        return options.single()
    }

    private fun drawerView(): UiObject2 {
        val drawers = device.findObjects(drawer)
        assertEquals(
            "Exactly one open menu drawer, expected: 1, actual: ${drawers.size}",
            1,
            drawers.size
        )
        return drawers.single()
    }
}
