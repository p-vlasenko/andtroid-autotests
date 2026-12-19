package dev.catalog.tests

import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.Condition
import androidx.test.uiautomator.UiDevice
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import java.io.File

class DemoRule : TestRule {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    val device: UiDevice = UiDevice.getInstance(instrumentation)
    private lateinit var id: String

    fun step(message: String) {
        Log.i(TAG, "[$id] $message")
    }

    override fun apply(base: Statement, description: Description) = object : Statement() {
        override fun evaluate() {
            id = "${description.className}.${description.methodName}"
            var failure: Throwable? = null
            var reset = false
            try {
                step("Reset ${DemoApp.PACKAGE}")
                DemoApp.reset(device)
                reset = true
                step("Launch demo app")
                DemoApp.launch(device)
                checkForeground()
                base.evaluate()
                checkForeground()
                step("Passed")
            } catch (error: Throwable) {
                failure = error
                Log.e(TAG, "[$id] Failed", error)
                runCatching { step("Active window: ${foregroundPackage()}") }
                runCatching { screenshot() }.onFailure {
                    error.addSuppressed(it)
                    Log.e(TAG, "[$id] Screenshot failed", it)
                }
                throw error
            } finally {
                if (reset) {
                    runCatching { device.executeShellCommand("am force-stop ${DemoApp.PACKAGE}") }
                        .onFailure {
                            Log.e(TAG, "[$id] Cleanup failed", it)
                            failure?.addSuppressed(it) ?: throw it
                        }
                }
            }
        }
    }

    private fun checkForeground() {
        // APK 2.3.0 may immediately request the camera again after the first denial.
        repeat(2) {
            val source = foregroundPackage()
            if (source == DemoApp.PACKAGE) return
            step("Check foreground window from $source")
            SystemDialogs.dismissCameraRequest(device, source)
            step("Denied camera permission")
        }
        val source = foregroundPackage()
        check(source == DemoApp.PACKAGE) { "Unexpected foreground window after denial: $source" }
    }

    private fun foregroundPackage(): String? {
        device.waitForIdle(2_000)
        // The active accessibility root can briefly disappear during a window transition.
        return device.wait(Condition<UiDevice, String?> {
            instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString()
        }, 2_000)
    }

    private fun screenshot() {
        val dir = InstrumentationRegistry.getArguments().getString("screenshots") ?: "/data/local/tmp"
        require(dir.matches(Regex("/data/local/tmp(/catalog-[a-zA-Z0-9]+)?")))
        val name = id.replace(Regex("[^A-Za-z0-9_.-]"), "_") + ".png"
        val file = File(instrumentation.targetContext.getExternalFilesDir(null), name)
        check(device.takeScreenshot(file)) { "Could not capture $name" }
        // Gradle uninstalls the harness after instrumentation, including its external files.
        device.executeShellCommand("cp ${file.path} $dir/$name")
        val bytes = device.executeShellCommand("stat -c %s $dir/$name").trim().toLongOrNull()
        check(bytes == file.length() && bytes > 0) { "Could not export $name" }
        step("Saved $dir/$name")
    }

    private companion object {
        const val TAG = "CatalogTest"
    }
}
