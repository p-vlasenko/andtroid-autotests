package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catalog.components.Product
import dev.catalog.components.ProductInfo
import dev.catalog.components.usdAmount
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import java.math.BigDecimal

internal class CheckoutReviewScreen(private val device: UiDevice) {
    private val title = By.res(DemoApp.PACKAGE, "enterShippingAddressTV")
        .text("Review your order")
    private val orderList = By.res(DemoApp.PACKAGE, "placeOrderRV")
        .desc("Displays list of selected products")
    private val rowTitle = By.res(DemoApp.PACKAGE, "titleTV")
    private val items = By.res(DemoApp.PACKAGE, "itemNumberTV")
    private val scrollView = By.res(DemoApp.PACKAGE, "checkoutSV")
    private val shipping = By.res(DemoApp.PACKAGE, "dhlTV").text("DHL Standard Delivery")
    private val shippingAmount = By.res(DemoApp.PACKAGE, "amountTV")
    private val total = By.res(DemoApp.PACKAGE, "totalAmountTV")
    private val submitButton = By.res(DemoApp.PACKAGE, "paymentBtn").text("Place Order")
    private val rowInfo = ProductInfo(rowTitle, By.res(DemoApp.PACKAGE, "priceTV"), "review order row")

    fun assertOpened() {
        val shown = device.wait(Until.hasObject(title), 10_000)
        assertTrue(
            "Review screen did not open, section titles: ${sectionTitles()}",
            shown
        )
        val titles = device.findObjects(title)
        assertEquals(
            "Exactly one review title, expected: 1, actual: ${titles.map { it.text }}",
            1,
            titles.size
        )
    }

    fun assertRow(expected: Product, quantity: Int) {
        val lists = device.findObjects(orderList)
        assertEquals(
            "Exactly one review order list, expected: 1, actual: ${lists.map { it.contentDescription }}",
            1,
            lists.size
        )
        val named = By.copy(rowTitle).text(expected.name)
        val cards = lists.single().children.filter { it.hasObject(named) }
        assertEquals(
            "Exactly one review row for ${expected.name}, visible titles: ${rowTitles(lists.single())}",
            1,
            cards.size
        )
        assertEquals("Review row for ${expected.name}", expected, rowInfo.read(cards.single()))
        val counter = By.copy(items).text("$quantity Items")
        val shown = device.wait(Until.hasObject(counter), 5_000)
        assertTrue(
            "Review counter did not show $quantity Items, actual: ${device.findObjects(items).map { it.text }}",
            shown
        )
        val counters = device.findObjects(items)
        assertEquals(
            "Exactly one review items counter, expected: 1, actual: ${counters.map { it.text }}",
            1,
            counters.size
        )
        assertEquals(
            "Review items counter text, expected: $quantity Items, actual: ${counters.single().text}",
            "$quantity Items",
            counters.single().text
        )
    }

    fun assertShipping() {
        revealShipping()
        val rows = device.findObjects(shipping)
        assertEquals(
            "Exactly one DHL delivery row, expected: 1, actual: ${rows.map { it.text }}",
            1,
            rows.size
        )
        val amounts = device.findObjects(shippingAmount)
        assertEquals(
            "Exactly one shipping amount, expected: 1, actual: ${amounts.map { it.text }}",
            1,
            amounts.size
        )
        val actual = usdAmount(amounts.single().text, "Shipping amount")
        assertEquals(
            "Shipping amount, expected: $SHIPPING_COST, actual: $actual",
            SHIPPING_COST.stripTrailingZeros(),
            actual.stripTrailingZeros()
        )
    }

    fun assertTotal(expected: BigDecimal) {
        val shown = device.wait(Until.hasObject(total), 5_000)
        assertTrue(
            "Review total did not appear, visible: ${device.findObjects(total).map { it.text }}",
            shown
        )
        val totals = device.findObjects(total)
        assertEquals(
            "Exactly one review total, expected: 1, actual: ${totals.map { it.text }}",
            1,
            totals.size
        )
        val actual = usdAmount(totals.single().text, "Review total")
        assertEquals(
            "Review total, expected: $expected, actual: $actual",
            expected.stripTrailingZeros(),
            actual.stripTrailingZeros()
        )
    }

    fun place(): CheckoutCompleteScreen {
        assertTrue("Place Order button did not appear", device.wait(Until.hasObject(submitButton), 5_000))
        val buttons = device.findObjects(submitButton)
        assertEquals(
            "Exactly one Place Order button, expected: 1, actual: ${buttons.map { it.text }}",
            1,
            buttons.size
        )
        buttons.single().click()
        return CheckoutCompleteScreen(device)
    }

    private fun revealShipping() {
        if (device.wait(Until.hasObject(shipping), VISIBLE_TIMEOUT)) return
        repeat(MAX_SCROLLS) {
            val views = device.findObjects(scrollView)
            assertEquals(
                "Exactly one checkout scroll view, expected: 1, actual: ${views.size}",
                1,
                views.size
            )
            views.single().scroll(Direction.DOWN, SCROLL_STEP, SCROLL_SPEED)
            if (device.wait(Until.hasObject(shipping), VISIBLE_TIMEOUT)) return
        }
        throw AssertionError(
            "DHL delivery row did not appear after $MAX_SCROLLS scrolls, visible DHL rows: " +
                device.findObjects(shipping).size
        )
    }

    private fun sectionTitles() =
        device.findObjects(By.res(DemoApp.PACKAGE, "enterShippingAddressTV")).map { it.text }

    private fun rowTitles(list: UiObject2) = list.findObjects(rowTitle).map { it.text }

    companion object {
        val SHIPPING_COST = BigDecimal("5.99")

        private const val VISIBLE_TIMEOUT = 2_000L
        private const val MAX_SCROLLS = 5
        private const val SCROLL_STEP = 0.6f

        // A slow drag avoids inertial fling, whose momentum makes the amount of
        // movement per scroll gesture unpredictable.
        private const val SCROLL_SPEED = 1500
    }
}
