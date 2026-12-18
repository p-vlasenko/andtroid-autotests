package dev.catalog.tests

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class ProductDetail(private val device: UiDevice) {
    private val headerTitle = By.res(DemoApp.PACKAGE, "productTV")
    private val info = ProductInfo(headerTitle, By.res(DemoApp.PACKAGE, "priceTV"), "product detail")

    fun assertProductShown(expected: Product) {
        val shown = device.wait(Until.hasObject(By.copy(headerTitle).text(expected.name)), 10_000)
        assertTrue(
            "Expected detail of ${expected.name}, visible titles: ${device.findObjects(headerTitle).map { it.text }}",
            shown
        )
        assertEquals("Product detail for ${expected.name}", expected, info.read(device))
    }
}
