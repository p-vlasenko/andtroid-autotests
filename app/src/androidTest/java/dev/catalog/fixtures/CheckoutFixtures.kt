package dev.catalog.fixtures

/**
 * Fictional checkout data. The payment values are synthetic and must never
 * appear in step logs, assertion messages or reports.
 */
internal object CheckoutFixtures {
    const val fullName = "Demo Tester"
    const val address = "Test Lane 1"
    const val city = "Testville"
    const val zip = "10001"
    const val country = "USA"

    const val cardNumber = "4111111111111111"
    const val expiration = "1229"
    const val securityCode = "738"
}
