package dev.catalog.tests

import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until

internal object SystemDialogs {
    private const val CONTROLLER = "com.android.permissioncontroller"

    fun dismissCameraRequest(device: UiDevice, source: String?) {
        check(source == CONTROLLER) { "Unexpected foreground window from $source" }
        val messages = device.findObjects(By.res(CONTROLLER, "permission_message")).map { it.text }
        val deny = device.findObjects(
            By.pkg(CONTROLLER).text("DON’T ALLOW").enabled(true).clickable(true)
        )
        val action = deny.singleOrNull()?.resourceName
        val expected = setOf(
            "$CONTROLLER:id/permission_deny_button",
            "$CONTROLLER:id/permission_deny_and_dont_ask_again_button"
        )
        check(messages == listOf("Allow My Demo App to take pictures and record video?") &&
            action != null && action in expected
        ) { "Unexpected dialog from $source: $messages, deny action: $action" }
        deny.single().click()
        check(device.wait(Until.gone(By.res(action)), 5_000)) {
            "Camera permission action still visible: $action"
        }
    }
}
