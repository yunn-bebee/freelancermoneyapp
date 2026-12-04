package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.util.MoneyValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyValidatorTest {

    @Test
    fun `valid amount returns true`() {
        assertTrue(MoneyValidator.isValid("100.50"))
    }

    @Test
    fun `integer amount returns true`() {
        assertTrue(MoneyValidator.isValid("50"))
    }

    @Test
    fun `minimum valid amount returns true`() {
        assertTrue(MoneyValidator.isValid("0.01"))
    }

    @Test
    fun `maximum valid amount returns true`() {
        assertTrue(MoneyValidator.isValid("1000000"))
    }

    @Test
    fun `zero amount returns false`() {
        assertFalse(MoneyValidator.isValid("0"))
    }

    @Test
    fun `amount below minimum returns false`() {
        assertFalse(MoneyValidator.isValid("0.009"))
    }

    @Test
    fun `amount above maximum returns false`() {
        assertFalse(MoneyValidator.isValid("1000000.01"))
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
