package dev.catalog.tests

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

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
        menu.open()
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
}
