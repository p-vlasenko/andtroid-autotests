package dev.catalog.tests

import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import org.junit.Assert.assertEquals
import java.math.BigDecimal

internal data class Product(val name: String, val price: BigDecimal)

internal class ProductInfo(
    private val title: BySelector,
    private val price: BySelector,
    private val where: String,
) {
    fun read(device: UiDevice): Product = from(device.findObjects(title), device.findObjects(price))

    fun read(scope: UiObject2): Product = from(scope.findObjects(title), scope.findObjects(price))

    private fun from(titles: List<UiObject2>, prices: List<UiObject2>): Product {
        assertEquals("Exactly one product title in $where, actual: ${titles.map { it.text }}", 1, titles.size)
        assertEquals("Exactly one product price in $where, actual: ${prices.map { it.text }}", 1, prices.size)
        val name = checkNotNull(titles.single().text) { "Product title in $where is not displayed" }
        val raw = prices.single().text
        val amount = raw?.takeIf { it.startsWith("$") }?.drop(1)?.trim()?.toBigDecimalOrNull()
        checkNotNull(amount) { "Product price in $where is not a USD amount, displayed: $raw" }
        return Product(name, amount)
    }
}
