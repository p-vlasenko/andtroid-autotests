package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catalog.components.CartButton
import dev.catalog.components.OrderRow
import dev.catalog.components.usdAmount
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import java.math.BigDecimal

internal class CartScreen(private val device: UiDevice) {
    private val screen = By.res(DemoApp.PACKAGE, "cartCL")
    private val screenTitle = By.res(DemoApp.PACKAGE, "productTV").text("My Cart")
    private val rows = By.res(DemoApp.PACKAGE, "productRV")
        .desc("Displays list of selected products")
    private val rowTitle = By.res(DemoApp.PACKAGE, "titleTV")
    private val items = By.res(DemoApp.PACKAGE, "itemsTV")
    private val total = By.res(DemoApp.PACKAGE, "totalPriceTV")
    private val emptyState = By.res(DemoApp.PACKAGE, "noItemCL")
    private val emptyTitle = By.res(DemoApp.PACKAGE, "noItemTitleTV").text("No Items")
    private val shopping = By.res(DemoApp.PACKAGE, "shoppingBt").text("Go Shopping")
    private val checkoutButton = By.res(DemoApp.PACKAGE, "cartBt").text("Proceed To Checkout")

    fun proceedToCheckout(): CheckoutAddressScreen {
        assertTrue(
            "Proceed to checkout button did not appear",
            device.wait(Until.hasObject(checkoutButton), 5_000)
        )
        val buttons = device.findObjects(checkoutButton)
        assertEquals(
            "Exactly one proceed to checkout button, expected: 1, actual: ${buttons.map { it.text }}",
            1,
            buttons.size
        )
        buttons.single().click()
        val address = CheckoutAddressScreen(device)
        address.assertOpened()
        return address
    }

    fun assertOpened() {
        assertTrue("My cart screen did not open", device.wait(Until.hasObject(screen), 10_000))
        assertEquals("Exactly one my cart screen, expected: 1, actual: ${device.findObjects(screen).size}", 1, device.findObjects(screen).size)
        assertTrue("My cart title did not appear", device.wait(Until.hasObject(screenTitle), 5_000))
        val titles = device.findObjects(screenTitle)
        assertEquals(
            "Exactly one my cart title, expected: 1, actual: ${titles.map { it.text }}",
            1,
            titles.size
        )
    }

    fun assertOnlyRow(name: String) {
        val containers = device.findObjects(rows)
        assertEquals(
            "Exactly one order list, expected: 1, actual: ${containers.map { it.contentDescription }}",
            1,
            containers.size
        )
        val cards = containers.single().children
        assertEquals("Exactly one row in my cart, actual: ${rowTitles(cards)}", 1, cards.size)
        assertTrue(
            "The only row in my cart must be $name, actual: ${rowTitles(cards)}",
            cards.single().hasObject(By.copy(rowTitle).text(name))
        )
    }

    fun row(name: String) = OrderRow(device, rows, name)

    fun assertTotals(positions: Int, expectedTotal: BigDecimal) {
        val expectedItems = By.copy(items).text("$positions Items")
        val shown = device.wait(Until.hasObject(expectedItems), 5_000)
        assertTrue(
            "Items counter did not show $positions Items, actual: ${device.findObjects(items).map { it.text }}",
            shown
        )
        // Uniqueness is checked on the counter itself, whatever its text is.
        val counters = device.findObjects(items)
        assertEquals(
            "Exactly one items counter, expected: 1, actual: ${counters.map { it.text }}",
            1,
            counters.size
        )
        assertEquals(
            "Items counter text, expected: $positions Items, actual: ${counters.single().text}",
            "$positions Items",
            counters.single().text
        )
        val totalShown = device.wait(Until.hasObject(total), 5_000)
        assertTrue(
            "Total price did not appear, visible: ${device.findObjects(total).map { it.text }}",
            totalShown
        )
        val totals = device.findObjects(total)
        assertEquals(
            "Exactly one total price, expected: 1, actual: ${totals.map { it.text }}",
            1,
            totals.size
        )
        val actual = usdAmount(totals.single().text, "My cart total price")
        assertEquals(
            "My cart total for $positions items, expected: $expectedTotal, actual: $actual",
            expectedTotal.stripTrailingZeros(),
            actual.stripTrailingZeros()
        )
    }

    fun assertEmpty(name: String) {
        val state = By.copy(emptyState).hasDescendant(emptyTitle)
        assertTrue("Empty cart state did not appear", device.wait(Until.hasObject(state), 10_000))
        val states = device.findObjects(state)
        assertEquals("Exactly one empty cart state, expected: 1, actual: ${states.size}", 1, states.size)
        val buttons = states.single().findObjects(shopping)
        assertEquals(
            "Exactly one Go Shopping button, expected: 1, actual: ${buttons.map { it.text }}",
            1,
            buttons.size
        )
        assertTrue(
            "The removed $name is still visible",
            device.wait(Until.gone(By.text(name)), 5_000)
        )
        assertEquals(
            "Order rows after removing the only item, expected: 0, actual: ${device.findObjects(rows).size}",
            0,
            device.findObjects(rows).size
        )
        assertEquals(
            "Row titles after removing the only item, expected: 0, actual: ${device.findObjects(rowTitle).map { it.text }}",
            0,
            device.findObjects(rowTitle).size
        )
        CartButton(device).assertBadgeHidden()
    }

    private fun rowTitles(cards: List<UiObject2>) =
        cards.map { card -> card.findObjects(rowTitle).map { it.text } }
}
