package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class LoginScreen(private val device: UiDevice) {
    private val submitButton = By.res(DemoApp.PACKAGE, "loginBtn")
        .desc("Tap to login with given credentials")
    private val formTitle = By.res(DemoApp.PACKAGE, "loginTV").text("Login")
    private val usernameError = By.res(DemoApp.PACKAGE, "nameErrorTV")
    private val passwordError = By.res(DemoApp.PACKAGE, "passwordErrorTV")
    private val errorIcon = By.res(DemoApp.PACKAGE, "usernameErrorIV").desc("Indicates error")

    fun selectUser(displayName: String) {
        val saved = By.text(displayName)
        val shown = device.wait(Until.hasObject(saved), 10_000)
        assertTrue(
            "Expected saved username $displayName, visible: ${device.findObjects(saved).map { it.text }}",
            shown
        )
        val options = device.findObjects(saved)
        assertEquals(
            "Exactly one saved username $displayName, expected: 1, actual: ${options.map { it.text }}",
            1,
            options.size
        )
        assertEquals(
            "Saved username action for $displayName",
            SAVED_NAME_DESC,
            options.single().contentDescription?.toString()
        )
        options.single().click()
    }

    fun submit() {
        assertTrue("Login button did not appear", device.wait(Until.hasObject(submitButton), 5_000))
        val buttons = device.findObjects(submitButton)
        assertEquals(
            "Exactly one login button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
            1,
            buttons.size
        )
        buttons.single().click()
    }

    fun assertUsernameRequired(message: String) {
        val error = By.copy(usernameError).text(message)
        val shown = device.wait(Until.hasObject(error), 5_000)
        assertTrue(
            "Expected username error '$message', actual: ${texts(usernameError)}",
            shown
        )
        val errors = device.findObjects(error)
        assertEquals(
            "Exactly one username error '$message', expected: 1, actual: ${errors.map { it.text }}",
            1,
            errors.size
        )
        assertTrue("Username error icon did not appear", device.wait(Until.hasObject(errorIcon), 5_000))
        val icons = device.findObjects(errorIcon)
        assertEquals(
            "Exactly one username error icon, expected: 1, actual: ${icons.map { it.contentDescription }}",
            1,
            icons.size
        )
        assertFormShown()
        assertTrue(
            "Unexpected lockout message for an empty form",
            device.wait(Until.gone(By.copy(passwordError).text(LOCKED_OUT_MESSAGE)), 5_000)
        )
    }

    fun assertLockedOut(message: String) {
        val error = By.copy(passwordError).text(message)
        val shown = device.wait(Until.hasObject(error), 5_000)
        assertTrue(
            "Expected lockout message '$message', actual: ${texts(passwordError)}",
            shown
        )
        val errors = device.findObjects(error)
        assertEquals(
            "Exactly one lockout message '$message', expected: 1, actual: ${errors.map { it.text }}",
            1,
            errors.size
        )
        assertFormShown()
        assertTrue(
            "Unexpected username error for a filled form",
            device.wait(Until.gone(By.copy(usernameError).text(USERNAME_REQUIRED_MESSAGE)), 5_000)
        )
    }

    private fun assertFormShown() {
        assertTrue("Login form title did not appear", device.wait(Until.hasObject(formTitle), 5_000))
        val titles = device.findObjects(formTitle)
        assertEquals(
            "Exactly one login form title, expected: 1, actual: ${titles.map { it.text }}",
            1,
            titles.size
        )
        assertTrue("Login form button did not appear", device.wait(Until.hasObject(submitButton), 5_000))
        val buttons = device.findObjects(submitButton)
        assertEquals(
            "Exactly one login form button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
            1,
            buttons.size
        )
    }

    private fun texts(selector: BySelector) = device.findObjects(selector).map { it.text }

    companion object {
        const val STANDARD_USER = "bod@example.com"
        const val LOCKED_USER = "alice@example.com (locked out)"
        const val LOCKED_OUT_MESSAGE = "Sorry this user has been locked out."
        const val USERNAME_REQUIRED_MESSAGE = "Username is required"
        private const val SAVED_NAME_DESC = "Tap to use this username for login"
    }
}
