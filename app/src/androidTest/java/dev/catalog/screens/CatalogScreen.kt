package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catalog.components.Product
import dev.catalog.components.ProductInfo
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal class CatalogScreen(private val device: UiDevice) {
    private val list = By.res(DemoApp.PACKAGE, "productRV")
    private val title = By.res(DemoApp.PACKAGE, "titleTV")
    private val price = By.res(DemoApp.PACKAGE, "priceTV")
    private val sortButton = By.res(DemoApp.PACKAGE, "sortIV")
        .desc("Shows current sorting order and displays available sorting options")
    private val productImage = By.res(DemoApp.PACKAGE, "productIV").desc("Product Image")
    private val cardInfo = ProductInfo(title, price, "catalog card")

    fun assertLoaded() {
        assertTrue("Catalog did not load", device.wait(Until.hasObject(list), 10_000))
        val lists = device.findObjects(list)
        assertEquals("Exactly one product list, expected: 1, actual: ${lists.size}", 1, lists.size)
    }

    fun assertProductVisible(expected: Product) {
        waitForCard(expected.name)
        assertEquals("Card for ${expected.name}", expected, cardInfo.read(card(expected.name)))
    }

    fun sortByPriceAscending() {
        val option = By.res(DemoApp.PACKAGE, "priceAscCL").hasDescendant(By.text("Price - Ascending"))
        assertTrue("Sort button did not appear", device.wait(Until.hasObject(sortButton), 5_000))
        val buttons = device.findObjects(sortButton)
        assertEquals(
            "Exactly one sort button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
            1,
            buttons.size
        )
        buttons.single().click()
        assertTrue("Sort dialog did not open", device.wait(Until.hasObject(option), 5_000))
        val options = device.findObjects(option)
        assertEquals(
            "Exactly one sort option Price - Ascending, expected: 1, actual: ${options.map { it.contentDescription }}",
            1,
            options.size
        )
        options.single().click()
        assertTrue("Sort dialog did not close", device.wait(Until.gone(option), 5_000))
        device.waitForIdle(5_000)
    }

    fun readAllProducts(): List<Product> {
        val seen = LinkedHashMap<String, Product>()
        var firstPage = 0
        var pages = 0
        var endConfirmed = false
        while (true) {
            readVisibleCards(seen)
            if (pages == 0) firstPage = seen.size
            pages++
            check(pages < MAX_PAGES) { "Catalog did not end after $pages pages, collected: ${seen.keys}" }
            val view = device.findObject(list)
            check(view != null) { "Catalog list disappeared after $pages pages" }
            if (!view.scroll(Direction.DOWN, SCROLL_STEP, SCROLL_SPEED)) {
                if (endConfirmed) break
                endConfirmed = true
            } else {
                endConfirmed = false
            }
        }
        check(seen.size > firstPage) {
            "Expected products beyond the first screen, first page: $firstPage, collected: ${seen.keys}"
        }
        return seen.values.toList()
    }

    fun openProduct(name: String): Product {
        waitForCard(name)
        val card = card(name)
        val expected = cardInfo.read(card)
        val images = card.findObjects(productImage)
        assertEquals("Product image in card for $name", 1, images.size)
        images.single().click()
        return expected
    }

    private fun waitForCard(name: String) {
        val named = By.copy(title).text(name)
        val loaded = device.wait(Until.hasObject(By.copy(list).hasDescendant(named)), 10_000)
        assertTrue(
            "Expected $name in catalog, visible titles: ${device.findObjects(title).map { it.text }}",
            loaded
        )
    }

    private fun card(name: String): UiObject2 {
        val named = By.copy(title).text(name)
        val catalogs = device.findObjects(list)
        assertEquals("Visible catalogs", 1, catalogs.size)
        val cards = catalogs.single().children.filter { it.hasObject(named) }
        assertEquals("Cards for $name", 1, cards.size)
        return cards.single()
    }

    private fun readVisibleCards(seen: MutableMap<String, Product>) {
        device.waitForIdle(2_000)
        val catalogs = device.findObjects(list)
        assertEquals("Visible catalogs", 1, catalogs.size)
        val cards = catalogs.single().children
            .sortedWith(compareBy({ it.visibleBounds.top }, { it.visibleBounds.left }))
        for (card in cards) {
            if (!card.hasObject(title) || !card.hasObject(price)) continue
            val product = cardInfo.read(card)
            val known = seen.putIfAbsent(product.name, product)
            check(known == null || known == product) {
                "Duplicate product ${product.name}: ${known?.price} and ${product.price}"
            }
        }
    }

    private companion object {
        const val MAX_PAGES = 30
        const val SCROLL_STEP = 0.4f

        // A slow drag avoids inertial fling, whose momentum makes the amount of
        // movement per scroll gesture unpredictable.
        const val SCROLL_SPEED = 1500
    }
}
