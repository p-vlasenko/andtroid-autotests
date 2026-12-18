package dev.catalog.tests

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
