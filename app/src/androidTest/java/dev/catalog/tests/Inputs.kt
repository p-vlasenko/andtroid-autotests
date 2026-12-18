package dev.catalog.tests

import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

// Used for the address lines, which are not sensitive and may stay in logs.
internal fun UiDevice.typeInto(field: BySelector, what: String, value: String) {
    val shown = wait(Until.hasObject(field), 5_000)
    assertTrue("$what did not appear, visible fields: ${findObjects(field).size}", shown)
    val inputs = findObjects(field)
    assertEquals("Exactly one $what, expected: 1, actual: ${inputs.size}", 1, inputs.size)
    inputs.single().setText(value)
}

// UiObject2.setText logs the value into logcat, so the cardholder name is
// set through a direct accessibility action instead, and only the character
// count is ever reported.
internal fun UiDevice.setTextQuiet(idName: String, what: String, value: String) {
    val field = By.res(DemoApp.PACKAGE, idName)
    val shown = wait(Until.hasObject(field), 5_000)
    assertTrue("$what did not appear, visible fields: ${findObjects(field).size}", shown)
    val inputs = findObjects(field)
    assertEquals("Exactly one $what, expected: 1, actual: ${inputs.size}", 1, inputs.size)
    val node = quietNode(idName, what)
    val arguments = Bundle()
    arguments.putCharSequence(
        AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
        value
    )
    check(node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
        "$what could not be filled"
    }
    val refreshed = findObjects(field)
    assertEquals(
        "Exactly one $what after typing, expected: 1, actual: ${refreshed.size}",
        1,
        refreshed.size
    )
    val entered = refreshed.single().text ?: ""
    assertEquals(
        "$what must hold the typed character count, actual length: ${entered.length}",
        value.length,
        entered.length
    )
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
    check(quietNode(idName, what).performAction(AccessibilityNodeInfo.ACTION_FOCUS)) {
        "$what could not take focus"
    }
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

// The node is found through the instrumentation UiAutomation, which does not
// log node actions, unlike UiObject2 and UiDevice.
private fun quietNode(idName: String, what: String): AccessibilityNodeInfo {
    val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    val root = checkNotNull(automation.rootInActiveWindow) {
        "No active window to fill $what"
    }
    val nodes = root.findAccessibilityNodeInfosByViewId("${DemoApp.PACKAGE}:id/$idName")
    assertEquals(
        "Exactly one $what node for typing, expected: 1, actual: ${nodes.map { it.viewIdResourceName }}",
        1,
        nodes.size
    )
    return nodes.single()
}
