package com.example.codemaster.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun hashPassword_usesUniqueSaltsAndVerifiesCorrectPassword() {
        val first = PasswordHasher.hashPassword("secret123")
        val second = PasswordHasher.hashPassword("secret123")

        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)

        assertTrue(PasswordHasher.verifyPassword("secret123", first.salt, first.hash))
        assertTrue(PasswordHasher.verifyPassword("secret123", second.salt, second.hash))
    }

    @Test
    fun verifyPassword_rejectsWrongPasswordAndMalformedHex() {
        val hashed = PasswordHasher.hashPassword("correctPass")

        assertFalse(PasswordHasher.verifyPassword("wrongPass", hashed.salt, hashed.hash))
        assertFalse(PasswordHasher.verifyPassword("correctPass", "not-hex", hashed.hash))
        assertFalse(PasswordHasher.verifyPassword("correctPass", hashed.salt, ""))
    }
}
