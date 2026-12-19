package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import dev.catalog.core.DemoApp
import dev.catalog.core.setTextQuiet
import dev.catalog.core.typeInto
import dev.catalog.fixtures.CheckoutFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class CheckoutAddressScreen(private val device: UiDevice) {
    private val title = By.res(DemoApp.PACKAGE, "enterShippingAddressTV")
        .text("Enter a shipping address")
    private val address1 = By.res(DemoApp.PACKAGE, "address1ET")
    private val city = By.res(DemoApp.PACKAGE, "cityET")
    private val zip = By.res(DemoApp.PACKAGE, "zipET")
    private val country = By.res(DemoApp.PACKAGE, "countryET")
    private val submitButton = By.res(DemoApp.PACKAGE, "paymentBtn").text("To Payment")
    private val fullNameError = By.res(DemoApp.PACKAGE, "fullNameErrorTV")
    private val fullNameErrorIcon = By.res(DemoApp.PACKAGE, "fullNameErrorIV")

    fun assertOpened() {
        val shown = device.wait(Until.hasObject(title), 10_000)
        assertTrue(
            "Shipping address screen did not open, section titles: ${sectionTitles()}",
            shown
        )
        val titles = device.findObjects(title)
        assertEquals(
            "Exactly one shipping address title, expected: 1, actual: ${titles.map { it.text }}",
            1,
            titles.size
        )
    }

    fun fillAddress() {
        device.typeInto(address1, "address line field", CheckoutFixtures.address)
        device.typeInto(city, "city field", CheckoutFixtures.city)
        device.typeInto(zip, "zip code field", CheckoutFixtures.zip)
        device.typeInto(country, "country field", CheckoutFixtures.country)
    }

    fun fillFullName() {
        device.setTextQuiet("fullNameET", "full name field", CheckoutFixtures.fullName)
    }

    fun submit() {
        assertTrue("To Payment button did not appear", device.wait(Until.hasObject(submitButton), 5_000))
        val buttons = device.findObjects(submitButton)
        assertEquals(
            "Exactly one To Payment button, expected: 1, actual: ${buttons.map { it.text }}",
            1,
            buttons.size
        )
        buttons.single().click()
    }

    fun assertFullNameRequired(message: String) {
        val error = By.copy(fullNameError).text(message)
        val shown = device.wait(Until.hasObject(error), 5_000)
        assertTrue(
            "Expected full name error '$message', actual: ${errorTexts()}",
            shown
        )
        val errors = device.findObjects(error)
        assertEquals(
            "Exactly one full name error '$message', expected: 1, actual: ${errors.map { it.text }}",
            1,
            errors.size
        )
        assertTrue(
            "Full name error icon did not appear",
            device.wait(Until.hasObject(fullNameErrorIcon), 5_000)
        )
        val icons = device.findObjects(fullNameErrorIcon)
        assertEquals(
            "Exactly one full name error icon, expected: 1, actual: ${icons.map { it.contentDescription }}",
            1,
            icons.size
        )
        assertOpened()
    }

    private fun sectionTitles() =
        device.findObjects(By.res(DemoApp.PACKAGE, "enterShippingAddressTV")).map { it.text }

    private fun errorTexts() =
        device.findObjects(fullNameError).map { it.text }

    companion object {
        const val FULL_NAME_REQUIRED_MESSAGE = "Please provide your full name."
    }
}
