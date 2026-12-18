package dev.catalog.tests

import androidx.test.uiautomator.UiDevice

internal object DemoApp {
    const val PACKAGE = "com.saucelabs.mydemoapp.android"

    fun reset(device: UiDevice) {
        check(device.executeShellCommand("getprop ro.kernel.qemu").trim() == "1") {
            "Use a disposable Android emulator to clear $PACKAGE data"
        }
        val cleared = device.executeShellCommand("pm clear $PACKAGE").trim()
        check(cleared == "Success") { "pm clear $PACKAGE failed: $cleared" }
    }

    fun launch(device: UiDevice) {
        val launch = device.executeShellCommand(
            "am start -W -a android.intent.action.MAIN " +
                "-c android.intent.category.LAUNCHER -n $PACKAGE/.view.activities.SplashActivity"
        )
        check("Status: ok" in launch) { "Could not launch $PACKAGE: $launch" }
    }
}
