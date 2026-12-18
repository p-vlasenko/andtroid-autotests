package dev.catalog.tests

import android.os.ParcelFileDescriptor
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

// Also fills payment fields, so diagnostics must stay value-free.
internal fun UiDevice.typeInto(field: BySelector, what: String, value: String) {
    val shown = wait(Until.hasObject(field), 5_000)
    assertTrue("$what did not appear, visible fields: ${findObjects(field).size}", shown)
    val inputs = findObjects(field)
    assertEquals("Exactly one $what, expected: 1, actual: ${inputs.size}", 1, inputs.size)
    inputs.single().setText(value)
}

// UiDevice logs the value, the decodable key codes and the shell command of
// every typing method into logcat, so secret digits are injected through
// UiAutomation directly, and only the digit count is ever reported.
internal fun UiDevice.typeSecret(idName: String, what: String, value: String) {
    val field = By.res(DemoApp.PACKAGE, idName)
    val shown = wait(Until.hasObject(field), 5_000)
    assertTrue("$what did not appear, visible fields: ${findObjects(field).size}", shown)
    val inputs = findObjects(field)
    assertEquals("Exactly one $what, expected: 1, actual: ${inputs.size}", 1, inputs.size)
    check(value.isNotEmpty() && value.all { it.isDigit() }) {
        "$what must be injected as digits"
    }
    focusField(idName, what)
    val output = injectedOutput("input text $value")
    check(output.isEmpty()) { "Text injection for $what failed" }
    val refreshed = findObjects(field)
    assertEquals(
        "Exactly one $what after typing, expected: 1, actual: ${refreshed.size}",
        1,
        refreshed.size
    )
    val entered = refreshed.single().text ?: ""
    assertEquals(
        "$what must hold the typed number of digits, actual digit count: ${entered.count { it.isDigit() }}",
        value.length,
        entered.count { it.isDigit() }
    )
}

private fun injectedOutput(command: String): String {
    val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    val descriptor = automation.executeShellCommand(command)
    return ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { stream ->
        stream.readBytes().decodeToString().trim()
    }
}

// Focusing through accessibility avoids a tap, so the soft keyboard never
// covers the fields that follow.
private fun UiDevice.focusField(idName: String, what: String) {
    val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    val root = checkNotNull(automation.rootInActiveWindow) {
        "No active window to focus $what"
    }
    val nodes = root.findAccessibilityNodeInfosByViewId("${DemoApp.PACKAGE}:id/$idName")
    assertEquals(
        "Exactly one $what node for focus, expected: 1, actual: ${nodes.map { it.viewIdResourceName }}",
        1,
        nodes.size
    )
    check(nodes.single().performAction(AccessibilityNodeInfo.ACTION_FOCUS)) {
        "$what could not take focus"
    }
}
