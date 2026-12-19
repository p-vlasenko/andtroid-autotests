package dev.catalog.screens

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catalog.components.CartButton
import dev.catalog.components.Product
import dev.catalog.components.ProductInfo
import dev.catalog.components.swatchColor
import dev.catalog.core.DemoApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal const val DEFAULT_COLOR = "Black"
internal const val BLUE_COLOR = "Blue"

internal class ProductDetailScreen(private val device: UiDevice) {
    private val headerTitle = By.res(DemoApp.PACKAGE, "productTV")
    private val info = ProductInfo(headerTitle, By.res(DemoApp.PACKAGE, "priceTV"), "product detail")
    private val colors = By.res(DemoApp.PACKAGE, "colorRV")
        .desc("Displays available colors of selected product")
    private val swatch = By.res(DemoApp.PACKAGE, "colorIV")
    private val indicator = By.res(DemoApp.PACKAGE, "aroundIV")
        .desc("Indicates when color is selected")
    private val addButton = By.res(DemoApp.PACKAGE, "cartBt")
        .desc("Tap to add product to cart")

    fun assertProductShown(expected: Product) {
        val shown = device.wait(Until.hasObject(By.copy(headerTitle).text(expected.name)), 10_000)
        assertTrue(
            "Expected detail of ${expected.name}, visible titles: ${device.findObjects(headerTitle).map { it.text }}",
            shown
        )
        assertEquals("Product detail for ${expected.name}", expected, info.read(device))
    }

    fun selectColor(color: String) {
        val variant = swatch(color)
        variant.click()
        // The indicator is a direct sibling of the selected swatch inside the
        // same color item, so its move to $color is a waitable tree state.
        val selected = By.hasChild(indicator).hasChild(By.copy(swatch).desc("$color color"))
        val moved = device.wait(Until.hasObject(selected), 5_000)
        assertTrue(
            "Selection indicator did not move to $color, visible swatches: ${descriptions()}",
            moved
        )
        assertColorSelected(color)
    }

    fun assertColorSelected(color: String) {
        val selected = By.hasChild(indicator).hasChild(By.copy(swatch).desc("$color color"))
        val state = device.wait(Until.hasObject(selected), 5_000)
        assertTrue(
            "Selection indicator does not wrap $color, visible swatches: ${descriptions()}",
            state
        )
        val items = device.findObjects(selected)
        assertEquals(
            "Exactly one color item with the indicator for $color, expected: 1, actual: ${items.size}",
            1,
            items.size
        )
        val wrapped = items.single().findObjects(indicator)
        assertEquals("Exactly one selection indicator for $color", 1, wrapped.size)
        val bounds = wrapped.single().visibleBounds
        for (option in device.findObjects(swatch)) {
            val name = checkNotNull(option.contentDescription) {
                "Swatch without a color name in the detail of ${option.resourceName}"
            }
            assertEquals(
                "Selection indicator must wrap only $color",
                name == "$color color",
                bounds.contains(option.visibleBounds)
            )
        }
    }

    fun swatchColor(color: String): Int {
        val option = swatch(color)
        return device.swatchColor(option.visibleBounds, "$color color swatch on the detail screen")
    }

    fun addToCart(expectedBadge: Int) {
        assertTrue("Add to cart button did not appear", device.wait(Until.hasObject(addButton), 5_000))
        val buttons = device.findObjects(addButton)
        assertEquals(
            "Exactly one add to cart button, expected: 1, actual: ${buttons.map { it.contentDescription }}",
            1,
            buttons.size
        )
        buttons.single().click()
        CartButton(device).assertBadge(expectedBadge)
    }

    private fun swatch(color: String): UiObject2 {
        val variant = By.copy(swatch).desc("$color color")
        val shown = device.wait(Until.hasObject(By.copy(colors).hasDescendant(variant)), 5_000)
        assertTrue(
            "Expected $color color on the detail screen, visible swatches: ${descriptions()}",
            shown
        )
        val options = device.findObjects(variant)
        assertEquals(
            "Exactly one $color color swatch, expected: 1, actual: ${options.map { it.contentDescription }}",
            1,
            options.size
        )
        return options.single()
    }

    private fun descriptions() = device.findObjects(swatch).map { it.contentDescription }
}
