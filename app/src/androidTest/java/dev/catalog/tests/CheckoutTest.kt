package dev.catalog.tests

import dev.catalog.components.CartButton
import dev.catalog.core.DemoRule
import dev.catalog.fixtures.backpack
import dev.catalog.screens.CartScreen
import dev.catalog.screens.CatalogScreen
import dev.catalog.screens.CheckoutAddressScreen
import dev.catalog.screens.CheckoutPaymentScreen
import dev.catalog.screens.CheckoutReviewScreen
import dev.catalog.screens.LoginScreen
import dev.catalog.screens.MenuScreen
import dev.catalog.screens.ProductDetailScreen
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class CheckoutTest {
    @get:Rule
    val demo = DemoRule()

    @Test
    fun s11_missingFullNameShowsErrorAndStaysOnAddress() {
        val address = startCheckout()
        demo.step("Fill the address fields and leave the full name empty")
        address.fillAddress()
        demo.step("Submit the address form")
        address.submit()
        demo.step("Check the full name error on the open address form")
        address.assertFullNameRequired(CheckoutAddressScreen.FULL_NAME_REQUIRED_MESSAGE)
        demo.step("Check the payment screen did not open")
        CheckoutPaymentScreen(demo.device).assertNotOpened()
    }

    @Test
    fun s12_checkoutPlacesOrderWithComputedTotal() {
        val address = startCheckout()
        demo.step("Fill the shipping address")
        address.fillAddress()
        address.fillFullName()
        demo.step("Open the payment screen")
        address.submit()
        val payment = CheckoutPaymentScreen(demo.device)
        payment.assertOpened()
        demo.step("Fill the payment details")
        payment.fill()
        payment.assertBillingAddressChecked()
        demo.step("Open the review screen")
        payment.submit()
        val review = CheckoutReviewScreen(demo.device)
        review.assertOpened()
        demo.step("Check the ordered product and quantity before placing the order")
        review.assertRow(backpack, 1)
        demo.step("Check the shipping method and its amount")
        review.assertShipping()
        demo.step("Check the total as the item price plus shipping")
        review.assertTotal(backpack.price.add(CheckoutReviewScreen.SHIPPING_COST))
        demo.step("Place the order")
        val complete = review.place()
        demo.step("Check the order confirmation screen")
        complete.assertShown()
    }

    private fun startCheckout(): CheckoutAddressScreen {
        demo.step("Login as the demo user")
        val menu = MenuScreen(demo.device)
        menu.openLogin()
        val login = LoginScreen(demo.device)
        login.selectUser(LoginScreen.STANDARD_USER)
        login.submit()
        CatalogScreen(demo.device).assertLoaded()
        demo.step("Add Sauce Labs Backpack to the cart")
        CatalogScreen(demo.device).openProduct(backpack.name)
        ProductDetailScreen(demo.device).addToCart(1)
        demo.step("Open my cart and start checkout")
        CartButton(demo.device).open()
        val cart = CartScreen(demo.device)
        cart.assertOpened()
        cart.assertOnlyRow(backpack.name)
        return cart.proceedToCheckout()
    }
}
