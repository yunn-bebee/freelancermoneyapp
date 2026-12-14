package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.util.MoneyValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyValidatorTest {

    @Test
    fun `whole amount returns true`() {
        assertTrue(MoneyValidator.isValid("100500"))
    }

    @Test
    fun `minimum valid amount returns true`() {
        assertTrue(MoneyValidator.isValid("1"))
    }

    @Test
    fun `maximum valid amount returns true`() {
        assertTrue(MoneyValidator.isValid("1000000000"))
    }

    @Test
    fun `zero amount returns false`() {
        assertFalse(MoneyValidator.isValid("0"))
    }

    @Test
    fun `amount above maximum returns false`() {
        assertFalse(MoneyValidator.isValid("1000000001"))
    }

    @Test
    fun `decimal amount returns false`() {
        assertFalse(MoneyValidator.isValid("100.50"))
        assertFalse(MoneyValidator.isValid("0.5"))
    }

    @Test
    fun `negative amount returns false`() {
        assertFalse(MoneyValidator.isValid("-10"))
    }

    @Test
    fun `non-numeric input returns false`() {
        assertFalse(MoneyValidator.isValid("abc"))
    }

    @Test
    fun `empty input returns false`() {
        assertFalse(MoneyValidator.isValid(""))
    }

    @Test
    fun `blank input returns false`() {
        assertFalse(MoneyValidator.isValid("   "))
    }

    @Test
    fun `comma-formatted input returns false`() {
        assertFalse(MoneyValidator.isValid("1,000"))
    }
}
