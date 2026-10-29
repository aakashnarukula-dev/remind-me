package com.gurthuchey.design.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizePhoneTest {
    @Test fun plusNinetyOneWithSpaces() = assertEquals("9876543210", normalizeIndianPhone("+91 98765 43210"))
    @Test fun bareCountryCode() = assertEquals("9876543210", normalizeIndianPhone("919876543210"))
    @Test fun leadingZero() = assertEquals("9876543210", normalizeIndianPhone("09876543210"))
    @Test fun stripsNonDigits() = assertEquals("9876543210", normalizeIndianPhone("98a76-543210"))
    @Test fun shortStaysShort() = assertEquals("98765", normalizeIndianPhone("98765"))
    @Test fun typedEleventhDigitRejected() = assertEquals("9123456789", nextPhoneValue("9123456789", "91234567890"))
    @Test fun pasteStripsPrefix() = assertEquals("9876543210", nextPhoneValue("", "+91 98765 43210"))
    @Test fun typingAppends() = assertEquals("987654", nextPhoneValue("98765", "987654"))
    @Test fun pasteBareCountryCode() = assertEquals("9876543210", nextPhoneValue("", "919876543210"))
}
