package com.example.codemaster.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorsTest {

    @Test
    fun validateDisplayName_rejectsBlankAndShortNames() {
        assertNotNull(AuthValidators.validateDisplayName(""))
        assertNotNull(AuthValidators.validateDisplayName("   "))
        assertNotNull(AuthValidators.validateDisplayName("A"))
        assertNull(AuthValidators.validateDisplayName("Ali"))
        assertNull(AuthValidators.validateDisplayName("  Sara Khan "))
    }

    @Test
    fun validateEmail_acceptsValidAndRejectsInvalidEmails() {
        assertNotNull(AuthValidators.validateEmail(""))
        assertNotNull(AuthValidators.validateEmail("not-an-email"))
        assertNotNull(AuthValidators.validateEmail("user@domain"))
        assertNull(AuthValidators.validateEmail("student@codemaster.edu"))
        assertNull(AuthValidators.validateEmail("  ali.khan+1@example.com "))
    }

    @Test
    fun validateSignInPassword_requiresNonEmptyPassword() {
        assertNotNull(AuthValidators.validateSignInPassword(""))
        assertNull(AuthValidators.validateSignInPassword("1"))
    }

    @Test
    fun validateSignUpPassword_requiresAtLeastSixCharacters() {
        assertNotNull(AuthValidators.validateSignUpPassword(""))
        assertNotNull(AuthValidators.validateSignUpPassword("12345"))
        assertNull(AuthValidators.validateSignUpPassword("123456"))
    }

    @Test
    fun validateConfirmPassword_requiresExactMatch() {
        assertNotNull(AuthValidators.validateConfirmPassword("secret1", ""))
        assertNotNull(AuthValidators.validateConfirmPassword("secret1", "secret2"))
        assertNull(AuthValidators.validateConfirmPassword("secret1", "secret1"))
    }

    @Test
    fun displayNameFromEmail_capitalizesLocalPartOrFallsBack() {
        assertEquals("Ali.khan", AuthValidators.displayNameFromEmail("ali.khan@example.com"))
        assertEquals("Coder", AuthValidators.displayNameFromEmail("@example.com"))
    }
}
