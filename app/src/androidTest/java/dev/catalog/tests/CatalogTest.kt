package dev.catalog.tests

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
}
