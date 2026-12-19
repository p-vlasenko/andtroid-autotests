package dev.catalog.tests

import dev.catalog.components.CartButton
import dev.catalog.components.rgba
import dev.catalog.core.DemoRule
import dev.catalog.fixtures.backpack
import dev.catalog.screens.BLUE_COLOR
import dev.catalog.screens.CartScreen
import dev.catalog.screens.CatalogScreen
import dev.catalog.screens.DEFAULT_COLOR
import dev.catalog.screens.LoginScreen
import dev.catalog.screens.MenuScreen
import dev.catalog.screens.ProductDetailScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class CatalogTest {
    @get:Rule
    val demo = DemoRule()

    @Test
    fun s01_cleanLaunchShowsProductWithPrice() {
        demo.step("Check backpack name and price")
        CatalogScreen(demo.device).assertProductVisible(backpack)
    }

    @Test
    fun s02_validLoginShowsLogoutInMenu() {
        demo.step("Open Log In from the menu")
        val menu = MenuScreen(demo.device)
        menu.openLogin()
        demo.step("Login as the demo user")
        val login = LoginScreen(demo.device)
        login.selectUser(LoginScreen.STANDARD_USER)
        login.submit()
        demo.step("Wait for the catalog after login")
        CatalogScreen(demo.device).assertLoaded()
        demo.step("Check Log Out in the menu")
        menu.assertLoggedIn()
    }

    @Test
    fun s03_lockedAccountShowsLockoutMessage() {
        demo.step("Open Log In from the menu")
        MenuScreen(demo.device).openLogin()
        demo.step("Select the locked account and submit")
        val login = LoginScreen(demo.device)
        login.selectUser(LoginScreen.LOCKED_USER)
        login.submit()
        demo.step("Check the lockout message on the open form")
        login.assertLockedOut(LoginScreen.LOCKED_OUT_MESSAGE)
    }

    @Test
    fun s04_emptyUsernameShowsRequiredFieldError() {
        demo.step("Open Log In from the menu")
        MenuScreen(demo.device).openLogin()
        demo.step("Submit the empty login form")
        val login = LoginScreen(demo.device)
        login.submit()
        demo.step("Check the required username error on the open form")
        login.assertUsernameRequired(LoginScreen.USERNAME_REQUIRED_MESSAGE)
    }

    @Test
    fun s05_priceAscendingSortsCatalogData() {
        demo.step("Sort the catalog by price ascending")
        val catalog = CatalogScreen(demo.device)
        catalog.sortByPriceAscending()
        demo.step("Read every product while scrolling to the end")
        val products = catalog.readAllProducts()
        demo.step("Check the collected catalog data")
        val prices = products.map { it.price }
        assertTrue(
            "Expected several products beyond the first screen, actual: ${products.map { it.name }}",
            products.size >= 6
        )
        assertTrue("Expected several different prices, actual: $prices", prices.distinct().size >= 3)
        assertTrue(
            "Prices must not decrease, actual: $prices",
            prices.zipWithNext().all { (current, next) -> current <= next }
        )
        assertEquals(
            "First product ${products.first()} must have the minimum price, actual prices: $prices",
            prices.first(),
            prices.min()
        )
    }

    @Test
    fun s06_productDetailMatchesCatalogEntry() {
        demo.step("Open Sauce Labs Backpack from the catalog")
        val expected = CatalogScreen(demo.device).openProduct(backpack.name)
        demo.step("Check detail title and price against the catalog entry")
        ProductDetailScreen(demo.device).assertProductShown(expected)
    }

    @Test
    fun s07_selectedVariantShownInCart() {
        demo.step("Open Sauce Labs Backpack from the catalog")
        val expected = CatalogScreen(demo.device).openProduct(backpack.name)
        val detail = ProductDetailScreen(demo.device)
        demo.step("Check the detail and the default color")
        detail.assertProductShown(expected)
        detail.assertColorSelected(DEFAULT_COLOR)
        val black = detail.swatchColor(DEFAULT_COLOR)
        demo.step("Select Blue color")
        detail.selectColor(BLUE_COLOR)
        val blue = detail.swatchColor(BLUE_COLOR)
        assertNotEquals(
            "A different color must be selected: $BLUE_COLOR ${rgba(blue)}, $DEFAULT_COLOR ${rgba(black)}",
            black,
            blue
        )
        val cart = openCart()
        demo.step("Check the row shows the selected variant")
        cart.assertOnlyRow(backpack.name)
        val row = cart.row(backpack.name)
        assertEquals("Chosen item in my cart", expected, row.product())
        assertEquals("Quantity of the chosen item in my cart", 1, row.quantity())
        val shown = row.variantColor()
        assertEquals(
            "Cart row must show the selected $BLUE_COLOR variant: " +
                "detail swatch ${rgba(blue)}, cart row ${rgba(shown)}, $DEFAULT_COLOR ${rgba(black)}",
            blue,
            shown
        )
        assertNotEquals(
            "Cart row must not show the default $DEFAULT_COLOR variant: ${rgba(black)}",
            black,
            shown
        )
        demo.step("Check the totals for the chosen item")
        cart.assertTotals(1, expected.price)
        CartButton(demo.device).assertBadge(1)
    }

    @Test
    fun s08_twoUnitsShowOneRowWithTotal() {
        val cart = openBackpackCartWithTwoUnits()
        demo.step("Check the single row with quantity two")
        val row = cart.row(backpack.name)
        assertEquals(
            "Unit price must stay the same, expected: ${backpack.price}",
            backpack.price,
            row.product().price
        )
        cart.assertTotals(2, backpack.price.multiply(BigDecimal(2)))
        CartButton(demo.device).assertBadge(2)
    }

    @Test
    fun s09_decrementUpdatesCounterAndTotal() {
        val cart = openBackpackCartWithTwoUnits()
        demo.step("Check the totals of two units before the decrease")
        cart.assertTotals(2, backpack.price.multiply(BigDecimal(2)))
        CartButton(demo.device).assertBadge(2)
        demo.step("Decrease the quantity to one unit")
        cart.row(backpack.name).decrease()
        demo.step("Check the recalculated counter and total")
        cart.assertOnlyRow(backpack.name)
        assertEquals("Quantity after the decrease", 1, cart.row(backpack.name).quantity())
        cart.assertTotals(1, backpack.price)
        CartButton(demo.device).assertBadge(1)
    }

    @Test
    fun s10_removingSoleItemShowsEmptyCart() {
        val cart = openBackpackCart()
        cart.assertOnlyRow(backpack.name)
        demo.step("Remove the only row")
        cart.row(backpack.name).remove()
        demo.step("Check the empty cart state")
        cart.assertEmpty(backpack.name)
    }

    private fun openCart(): CartScreen {
        demo.step("Add the product to the cart")
        ProductDetailScreen(demo.device).addToCart(1)
        demo.step("Open my cart")
        CartButton(demo.device).open()
        val cart = CartScreen(demo.device)
        cart.assertOpened()
        return cart
    }

    private fun openBackpackCart(): CartScreen {
        demo.step("Open Sauce Labs Backpack from the catalog")
        CatalogScreen(demo.device).openProduct(backpack.name)
        return openCart()
    }

    private fun openBackpackCartWithTwoUnits(): CartScreen {
        val cart = openBackpackCart()
        demo.step("Set the quantity to two units")
        cart.row(backpack.name).increase()
        cart.assertOnlyRow(backpack.name)
        assertEquals("Quantity after the increase", 2, cart.row(backpack.name).quantity())
        return cart
    }
}
