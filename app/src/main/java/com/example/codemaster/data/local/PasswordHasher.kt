package com.example.codemaster.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Holds a generated password hash and its random per-user salt, both hex-encoded.
 */
data class PasswordHashResult(
    val hash: String,
    val salt: String
)

/**
 * Pure JVM/Android helper for salted PBKDF2-HMAC-SHA256 password hashing and verification.
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val SALT_BYTES = 16
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256

    private val secureRandom = SecureRandom()

    fun hashPassword(password: String): PasswordHashResult {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val hash = pbkdf2(password.toCharArray(), salt)
        return PasswordHashResult(
            hash = hash.toHex(),
            salt = salt.toHex()
        )
    }

    fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
        val salt = saltHex.fromHexOrNull() ?: return false
        val expectedHash = expectedHashHex.fromHexOrNull() ?: return false
        val candidateHash = pbkdf2(password.toCharArray(), salt)
        return MessageDigest.isEqual(candidateHash, expectedHash)
    }

    private fun pbkdf2(passwordChars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String =
        joinToString(separator = "") { byte -> "%02x".format(byte) }

    private fun String.fromHexOrNull(): ByteArray? {
        if (isEmpty() || length % 2 != 0) return null
        return try {
            ByteArray(length / 2) { index ->
                val high = this[index * 2].digitToInt(16)
                val low = this[index * 2 + 1].digitToInt(16)
                ((high shl 4) or low).toByte()
            }
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
