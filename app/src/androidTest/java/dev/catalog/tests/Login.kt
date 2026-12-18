package dev.catalog.tests

import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class Login(private val device: UiDevice) {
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
        assertEquals("Saved username $displayName", 1, options.size)
        assertEquals(
            "Saved username action for $displayName",
            SAVED_NAME_DESC,
            options.single().contentDescription?.toString()
        )
        options.single().click()
    }

    fun submit() {
        assertTrue("Login button", device.wait(Until.hasObject(submitButton), 5_000))
        device.findObject(submitButton).click()
    }

    fun assertUsernameRequired(message: String) {
        val shown = device.wait(Until.hasObject(By.copy(usernameError).text(message)), 5_000)
        assertTrue(
            "Expected username error '$message', actual: ${texts(usernameError)}",
            shown
        )
        assertTrue("Username error icon", device.wait(Until.hasObject(errorIcon), 5_000))
        assertFormShown()
        assertTrue(
            "Unexpected lockout message for an empty form",
            device.wait(Until.gone(By.copy(passwordError).text(LOCKED_OUT_MESSAGE)), 5_000)
        )
    }

    fun assertLockedOut(message: String) {
        val shown = device.wait(Until.hasObject(By.copy(passwordError).text(message)), 5_000)
        assertTrue(
            "Expected lockout message '$message', actual: ${texts(passwordError)}",
            shown
        )
        assertFormShown()
        assertTrue(
            "Unexpected username error for a filled form",
            device.wait(Until.gone(By.copy(usernameError).text(USERNAME_REQUIRED_MESSAGE)), 5_000)
        )
    }

    private fun assertFormShown() {
        assertTrue("Login form title", device.wait(Until.hasObject(formTitle), 5_000))
        assertTrue("Login form button", device.wait(Until.hasObject(submitButton), 5_000))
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
