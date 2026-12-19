package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import dev.catalog.core.DemoApp
import dev.catalog.core.setTextQuiet
import dev.catalog.core.typeSecret
import dev.catalog.fixtures.CheckoutFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class CheckoutPaymentScreen(private val device: UiDevice) {
    private val title = By.res(DemoApp.PACKAGE, "enterPaymentMethodTV")
        .text("Enter a payment method")
    private val cardNumber = By.res(DemoApp.PACKAGE, "cardNumberET")
    private val expiration = By.res(DemoApp.PACKAGE, "expirationDateET")
    private val securityCode = By.res(DemoApp.PACKAGE, "securityCodeET")
    private val billingAddress = By.res(DemoApp.PACKAGE, "billingAddressCB")
    private val submitButton = By.res(DemoApp.PACKAGE, "paymentBtn").text("Review Order")

    fun assertOpened() {
        val shown = device.wait(Until.hasObject(title), 10_000)
        assertTrue(
            "Payment screen did not open, section titles: ${sectionTitles()}",
            shown
        )
        val titles = device.findObjects(title)
        assertEquals(
            "Exactly one payment title, expected: 1, actual: ${titles.map { it.text }}",
            1,
            titles.size
        )
    }

    fun assertNotOpened() {
        val hidden = device.wait(Until.gone(title), 5_000)
        assertTrue(
            "Payment screen must stay closed after a rejected address, section titles: ${sectionTitles()}",
            hidden
        )
    }

    fun fill() {
        device.setTextQuiet("nameET", "payment name field", CheckoutFixtures.fullName)
        device.typeSecret("cardNumberET", "card number field", CheckoutFixtures.cardNumber)
        device.typeSecret("expirationDateET", "expiration field", CheckoutFixtures.expiration)
        device.typeSecret("securityCodeET", "security code field", CheckoutFixtures.securityCode)
    }

    fun assertBillingAddressChecked() {
        val shown = device.wait(Until.hasObject(billingAddress), 5_000)
        assertTrue("Billing address checkbox did not appear", shown)
        val boxes = device.findObjects(billingAddress)
        assertEquals(
            "Exactly one billing address checkbox, expected: 1, actual: ${boxes.map { it.text }}",
            1,
            boxes.size
        )
        assertEquals(
            "Billing address must stay the shipping address",
            true,
            boxes.single().isChecked
        )
    }

    fun submit() {
        assertTrue("Review Order button did not appear", device.wait(Until.hasObject(submitButton), 5_000))
        val buttons = device.findObjects(submitButton)
        assertEquals(
            "Exactly one Review Order button, expected: 1, actual: ${buttons.map { it.text }}",
            1,
            buttons.size
        )
        buttons.single().click()
    }

    private fun sectionTitles() =
        device.findObjects(By.res(DemoApp.PACKAGE, "enterPaymentMethodTV")).map { it.text }
}
