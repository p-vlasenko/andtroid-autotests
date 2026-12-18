package dev.catalog.tests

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
        Catalog(demo.device).assertProductVisible(backpack)
    }

    @Test
    fun s02_validLoginShowsLogoutInMenu() {
        demo.step("Open Log In from the menu")
        val menu = Menu(demo.device)
        menu.openLogin()
        demo.step("Login as the demo user")
        val login = Login(demo.device)
        login.selectUser(Login.STANDARD_USER)
        login.submit()
        demo.step("Wait for the catalog after login")
        Catalog(demo.device).assertLoaded()
        demo.step("Check Log Out in the menu")
        menu.assertLoggedIn()
    }

    @Test
    fun s03_lockedAccountShowsLockoutMessage() {
        demo.step("Open Log In from the menu")
        Menu(demo.device).openLogin()
        demo.step("Select the locked account and submit")
        val login = Login(demo.device)
        login.selectUser(Login.LOCKED_USER)
        login.submit()
        demo.step("Check the lockout message on the open form")
        login.assertLockedOut(Login.LOCKED_OUT_MESSAGE)
    }

    @Test
    fun s04_emptyUsernameShowsRequiredFieldError() {
        demo.step("Open Log In from the menu")
        Menu(demo.device).openLogin()
        demo.step("Submit the empty login form")
        val login = Login(demo.device)
        login.submit()
        demo.step("Check the required username error on the open form")
        login.assertUsernameRequired(Login.USERNAME_REQUIRED_MESSAGE)
    }

    @Test
    fun s05_priceAscendingSortsCatalogData() {
        demo.step("Sort the catalog by price ascending")
        val catalog = Catalog(demo.device)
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
        val expected = Catalog(demo.device).openProduct(backpack.name)
        demo.step("Check detail title and price against the catalog entry")
        ProductDetail(demo.device).assertProductShown(expected)
    }

    @Test
    fun s07_selectedVariantShownInCart() {
        demo.step("Open Sauce Labs Backpack from the catalog")
        val expected = Catalog(demo.device).openProduct(backpack.name)
        val detail = ProductDetail(demo.device)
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
        demo.step("Add the product to the cart")
        detail.addToCart(1)
        demo.step("Open my cart")
        CartButton(demo.device).open()
        val cart = Cart(demo.device)
        cart.assertOpened()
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
        demo.step("Open Sauce Labs Backpack from the catalog")
        val expected = Catalog(demo.device).openProduct(backpack.name)
        val detail = ProductDetail(demo.device)
        demo.step("Add the first unit to the cart")
        detail.addToCart(1)
        demo.step("Open my cart")
        CartButton(demo.device).open()
        val cart = Cart(demo.device)
        cart.assertOpened()
        demo.step("Increase the quantity to two units")
        val row = cart.row(backpack.name)
        assertEquals("Quantity before the increase", 1, row.quantity())
        row.increase()
        demo.step("Check the single row with quantity two")
        cart.assertOnlyRow(backpack.name)
        val increased = cart.row(backpack.name)
        assertEquals("Quantity after the increase", 2, increased.quantity())
        assertEquals(
            "Unit price must stay the same, expected: ${expected.price}",
            expected.price,
            increased.product().price
        )
        cart.assertTotals(2, expected.price.multiply(BigDecimal(2)))
        CartButton(demo.device).assertBadge(2)
    }

    @Test
    fun s09_decrementUpdatesCounterAndTotal() {
        demo.step("Open Sauce Labs Backpack from the catalog")
        val expected = Catalog(demo.device).openProduct(backpack.name)
        demo.step("Add the product and open my cart")
        ProductDetail(demo.device).addToCart(1)
        CartButton(demo.device).open()
        val cart = Cart(demo.device)
        cart.assertOpened()
        demo.step("Set the quantity to two units")
        cart.row(backpack.name).increase()
        assertEquals("Quantity before the decrease", 2, cart.row(backpack.name).quantity())
        demo.step("Decrease the quantity to one unit")
        cart.row(backpack.name).decrease()
        demo.step("Check the recalculated counter and total")
        cart.assertOnlyRow(backpack.name)
        assertEquals("Quantity after the decrease", 1, cart.row(backpack.name).quantity())
        cart.assertTotals(1, expected.price)
        CartButton(demo.device).assertBadge(1)
    }

    @Test
    fun s10_removingSoleItemShowsEmptyCart() {
        demo.step("Open Sauce Labs Backpack from the catalog")
        Catalog(demo.device).openProduct(backpack.name)
        demo.step("Add the product and open my cart")
        ProductDetail(demo.device).addToCart(1)
        CartButton(demo.device).open()
        val cart = Cart(demo.device)
        cart.assertOpened()
        cart.assertOnlyRow(backpack.name)
        demo.step("Remove the only row")
        cart.row(backpack.name).remove()
        demo.step("Check the empty cart state")
        cart.assertEmpty(backpack.name)
    }
}
