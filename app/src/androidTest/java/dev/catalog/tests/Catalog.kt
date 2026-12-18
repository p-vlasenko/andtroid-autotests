package dev.catalog.tests

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import java.math.BigDecimal

internal data class Product(val name: String, val price: BigDecimal)

internal val backpack = Product("Sauce Labs Backpack", BigDecimal("29.99"))

internal class Catalog(private val device: UiDevice) {
    private val list = By.res(DemoApp.PACKAGE, "productRV")
    private val title = By.res(DemoApp.PACKAGE, "titleTV")
    private val price = By.res(DemoApp.PACKAGE, "priceTV")

    fun assertProductVisible(expected: Product) {
        val named = By.copy(title).text(expected.name)
        val loaded = device.wait(Until.hasObject(By.copy(list).hasDescendant(named)), 10_000)
        assertTrue(
            "Expected ${expected.name} in catalog, visible titles: ${device.findObjects(title).map { it.text }}",
            loaded
        )

        val catalogs = device.findObjects(list)
        assertEquals("Visible catalogs", 1, catalogs.size)
        val cards = catalogs.single().children.filter { it.hasObject(named) }
        assertEquals("Cards for ${expected.name}", 1, cards.size)
        val card = cards.single()
        val titles = card.findObjects(title).map { it.text }
        assertEquals("Product name", listOf(expected.name), titles)

        val prices = card.findObjects(price).map { it.text }
        assertEquals("Prices for ${expected.name}: $prices", 1, prices.size)
        val raw = prices.single()
        val amount = raw?.takeIf { it.startsWith("$") }?.drop(1)?.trim()?.toBigDecimalOrNull()
        assertEquals("USD price for ${expected.name}, displayed: $raw", expected.price, amount)
    }
}
