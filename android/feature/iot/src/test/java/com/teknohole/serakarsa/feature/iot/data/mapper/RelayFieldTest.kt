package com.teknohole.serakarsa.feature.iot.data.mapper

import com.teknohole.serakarsa.feature.iot.presentation.device.RelayField
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelayFieldTest {
    @Test
    fun validatesNameAndOptionalDescription() {
        assertFalse(RelayField.Name.valid("  "))
        assertTrue(RelayField.Name.valid("a".repeat(50)))
        assertFalse(RelayField.Name.valid("a".repeat(51)))
        assertTrue(RelayField.Description.valid(""))
        assertTrue(RelayField.Description.valid("a".repeat(255)))
        assertFalse(RelayField.Description.valid("a".repeat(256)))
    }
}
