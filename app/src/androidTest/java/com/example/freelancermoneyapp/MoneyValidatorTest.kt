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
    fun `zero amount returns false`() {
        assertFalse(MoneyValidator.isValid("0"))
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
}