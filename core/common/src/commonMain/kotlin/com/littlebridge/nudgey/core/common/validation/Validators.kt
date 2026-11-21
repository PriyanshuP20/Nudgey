package com.littlebridge.nudgey.core.common.validation

/** Field-level validation shared by profile, auth and future forms. */
enum class ValidationError {
    BLANK,
    TOO_LONG,
    INVALID_EMAIL,
    WEAK_PASSWORD,
}

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val error: ValidationError) : ValidationResult
}

const val DISPLAY_NAME_MAX_LENGTH = 80
const val PASSWORD_MIN_LENGTH = 8

/** Trimmed, non-blank, at most 80 characters; whitespace edges are ignored. */
fun validateDisplayName(raw: String): ValidationResult {
    val trimmed = raw.trim()
    return when {
        trimmed.isBlank() -> ValidationResult.Invalid(ValidationError.BLANK)
        trimmed.length > DISPLAY_NAME_MAX_LENGTH ->
            ValidationResult.Invalid(ValidationError.TOO_LONG)
        else -> ValidationResult.Valid
    }
}

/** A deliberately light shape check; the backend remains authoritative. */
fun validateEmail(raw: String): ValidationResult {
    val email = raw.trim()
    return when {
        email.isBlank() -> ValidationResult.Invalid(ValidationError.BLANK)
        !email.contains('@') || email.startsWith('@') || email.endsWith('@') ->
            ValidationResult.Invalid(ValidationError.INVALID_EMAIL)
        else -> ValidationResult.Valid
    }
}

fun validatePassword(raw: String): ValidationResult = when {
    raw.isBlank() -> ValidationResult.Invalid(ValidationError.BLANK)
    raw.length < PASSWORD_MIN_LENGTH -> ValidationResult.Invalid(ValidationError.WEAK_PASSWORD)
    else -> ValidationResult.Valid
}
