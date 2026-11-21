package com.littlebridge.nudgey.core.common.validation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ValidatorsTest {
    @Test
    fun `display name trims edges and rejects blank or long names`() {
        assertIs<ValidationResult.Valid>(validateDisplayName("  Priyanshu  "))
        assertEquals(ValidationError.BLANK, invalid(validateDisplayName("   ")))
        assertEquals(ValidationError.TOO_LONG, invalid(validateDisplayName("a".repeat(81))))
    }

    @Test
    fun `email shape check rejects missing or edge at signs`() {
        assertIs<ValidationResult.Valid>(validateEmail("person@example.com"))
        assertEquals(ValidationError.BLANK, invalid(validateEmail("")))
        assertEquals(ValidationError.INVALID_EMAIL, invalid(validateEmail("person.example.com")))
        assertEquals(ValidationError.INVALID_EMAIL, invalid(validateEmail("@example.com")))
    }

    @Test
    fun `password requires the shared minimum length`() {
        assertIs<ValidationResult.Valid>(validatePassword("long enough"))
        assertEquals(ValidationError.BLANK, invalid(validatePassword(" ")))
        assertEquals(ValidationError.WEAK_PASSWORD, invalid(validatePassword("short")))
    }

    private fun invalid(result: ValidationResult): ValidationError =
        (result as ValidationResult.Invalid).error
}
