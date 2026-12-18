package dev.catalog.tests

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Test

class CatalogTest {
    @Test
    fun s01_cleanLaunchShowsProductWithPrice() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        DemoApp.launchClean(device)
        Catalog(device).assertProductVisible(backpack)
    }
}
