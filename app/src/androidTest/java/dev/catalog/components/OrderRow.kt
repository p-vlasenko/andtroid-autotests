package dev.catalog.components

import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals

internal class OrderRow(
    private val device: UiDevice,
    private val rows: BySelector,
    private val name: String,
) {
    private val title = By.res(DemoApp.PACKAGE, "titleTV")
    private val quantity = By.res(DemoApp.PACKAGE, "noTV")
    private val variant = By.res(DemoApp.PACKAGE, "colorIV")
        .desc("Displays color of selected product")
    private val info = ProductInfo(title, By.res(DemoApp.PACKAGE, "priceTV"), "order row")

    fun card(): UiObject2 {
        val containers = device.findObjects(rows)
        assertEquals(
            "Exactly one order list, expected: 1, actual: ${containers.map { it.contentDescription }}",
            1,
            containers.size
        )
        val cards = containers.single().children.filter { it.hasObject(By.copy(title).text(name)) }
        assertEquals(
            "Exactly one order row for $name, actual: ${titles(cards)}",
            1,
            cards.size
        )
        return cards.single()
    }

    fun product(): Product = info.read(card())

    fun quantity(): Int {
        val counters = card().findObjects(quantity)
        assertEquals(
            "Exactly one quantity counter in the row for $name, expected: 1, actual: ${counters.map { it.text }}",
            1,
            counters.size
        )
        val raw = counters.single().text
        val value = raw?.trim()?.toIntOrNull()
        checkNotNull(value) { "Quantity in the row for $name must be a number, displayed: $raw" }
        return value
    }

    fun variantColor(): Int {
        val swatches = card().findObjects(variant)
        assertEquals(
            "Exactly one color swatch in the row for $name, expected: 1, actual: ${swatches.map { it.contentDescription }}",
            1,
            swatches.size
        )
        return device.swatchColor(swatches.single().visibleBounds, "color swatch in the row for $name")
    }

    fun increase() {
        change(By.res(DemoApp.PACKAGE, "plusIV").desc("Increase item quantity"), 1)
    }

    fun decrease() {
        change(By.res(DemoApp.PACKAGE, "minusIV").desc("Decrease item quantity"), -1)
    }

    fun remove() {
        val button = By.res(DemoApp.PACKAGE, "removeBt").text("Remove Item")
        val actions = card().findObjects(button)
        assertEquals(
            "Exactly one remove button in the row for $name, expected: 1, actual: ${actions.map { it.text }}",
            1,
            actions.size
        )
        actions.single().click()
        val row = By.copy(rows).hasDescendant(By.copy(title).text(name))
        val removed = device.wait(Until.gone(row), 10_000)
        if (!removed) {
            throw AssertionError("Order row for $name was not removed, actual: ${titles(listOf(card()))}")
        }
    }

    private fun change(button: BySelector, delta: Int) {
        val target = quantity() + delta
        val actions = card().findObjects(button)
        assertEquals(
            "Exactly one quantity action in the row for $name, expected: 1, actual: ${actions.map { it.contentDescription }}",
            1,
            actions.size
        )
        actions.single().click()
        waitQuantity(target)
    }

    private fun waitQuantity(target: Int) {
        // The wait is scoped to this row: a longer order could hold the same
        // counter value in a different row.
        val counter = By.copy(quantity).text(target.toString())
        val updated = card().wait(Until.hasObject(counter), CHANGE_TIMEOUT)
        if (!updated) {
            throw AssertionError("Quantity in the row for $name did not become $target, actual: ${quantityTexts()}")
        }
    }

    private fun titles(cards: List<UiObject2>) = cards.map { it.findObjects(title).map { t -> t.text } }

    private fun quantityTexts() = card().findObjects(quantity).map { it.text }

    private companion object {
        const val CHANGE_TIMEOUT = 5_000L
    }
}
