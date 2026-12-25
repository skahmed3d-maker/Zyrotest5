package com.example

import com.example.data.isValidE164PhoneNumber
import com.example.data.isValidOtpCode
import com.example.data.normalizeE164PhoneNumber
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `normalize strips spaces dashes and parentheses`() {
        assertEquals("+923001234567", normalizeE164PhoneNumber(" +92 (300) 123-4567 "))
    }

    @Test
    fun `valid E164 phone numbers accepted`() {
        assertTrue(isValidE164PhoneNumber("+923001234567"))
        assertTrue(isValidE164PhoneNumber("+14155552671"))
        assertTrue(isValidE164PhoneNumber("+971501234567"))
    }

    @Test
    fun `invalid E164 phone numbers rejected`() {
        assertFalse(isValidE164PhoneNumber("03001234567"))
        assertFalse(isValidE164PhoneNumber("+0123456789"))
        assertFalse(isValidE164PhoneNumber("+92"))
        assertFalse(isValidE164PhoneNumber("+92abc123456"))
    }

    @Test
    fun `OTP requires exactly six numeric digits`() {
        assertTrue(isValidOtpCode("123456"))
        assertTrue(isValidOtpCode(" 004589 "))
        assertFalse(isValidOtpCode("12345"))
        assertFalse(isValidOtpCode("1234567"))
        assertFalse(isValidOtpCode("12ab56"))
    }
}
