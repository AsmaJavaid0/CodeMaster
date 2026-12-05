package com.example.codemaster.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.codemaster.data.local.PasswordHasher
import com.example.codemaster.data.local.UserDao
import com.example.codemaster.data.local.UserEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lightweight user model exposed to the UI layer (never contains password hashes or salts).
 */
data class AuthenticatedUser(
    val id: Long,
    val displayName: String,
    val email: String
)

/**
 * Result of a sign-in, sign-up, or password-reset operation.
 */
sealed interface AuthResult {
    data class Success(val user: AuthenticatedUser) : AuthResult
    data class Error(val message: String) : AuthResult
}

/**
 * Contract for local authentication backed by Room SQLite.
 */
interface AuthRepository {
    suspend fun signUp(displayName: String, email: String, password: String): AuthResult
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun resetPassword(email: String, newPassword: String): AuthResult
    suspend fun getUserById(userId: Long): AuthenticatedUser?
}

/**
 * Room-backed [AuthRepository] storing users in SQLite with salted PBKDF2 password hashes.
 */
class RoomAuthRepository(
    private val userDao: UserDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthRepository {

    override suspend fun signUp(
        displayName: String,
        email: String,
        password: String
    ): AuthResult = withContext(ioDispatcher) {
        val cleanName = displayName.trim()
        val normalizedEmail = email.trim().lowercase()

        if (userDao.findByEmail(normalizedEmail) != null) {
            return@withContext AuthResult.Error(
                "An account with this email already exists. Please sign in."
            )
        }

        val hashed = PasswordHasher.hashPassword(password)
        val entity = UserEntity(
            displayName = cleanName,
            email = normalizedEmail,
            passwordHash = hashed.hash,
            passwordSalt = hashed.salt
        )

        try {
            val userId = userDao.insertUser(entity)
            AuthResult.Success(
                AuthenticatedUser(
                    id = userId,
                    displayName = cleanName,
                    email = normalizedEmail
                )
            )
        } catch (_: SQLiteConstraintException) {
            AuthResult.Error("An account with this email already exists. Please sign in.")
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): AuthResult = withContext(ioDispatcher) {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.findByEmail(normalizedEmail)
            ?: return@withContext AuthResult.Error("Invalid email or password.")

        val passwordValid = PasswordHasher.verifyPassword(
            password = password,
            saltHex = user.passwordSalt,
            expectedHashHex = user.passwordHash
        )
        if (!passwordValid) {
            return@withContext AuthResult.Error("Invalid email or password.")
        }

        AuthResult.Success(user.toAuthenticatedUser())
    }

    override suspend fun resetPassword(
        email: String,
        newPassword: String
    ): AuthResult = withContext(ioDispatcher) {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.findByEmail(normalizedEmail)
            ?: return@withContext AuthResult.Error("No account found for that email address.")

        val hashed = PasswordHasher.hashPassword(newPassword)
        val updatedRows = userDao.updatePasswordByEmail(
            normalizedEmail = normalizedEmail,
            passwordHash = hashed.hash,
            passwordSalt = hashed.salt
        )
        if (updatedRows > 0) {
            AuthResult.Success(user.toAuthenticatedUser())
        } else {
            AuthResult.Error("Could not update password. Please try again.")
        }
    }

    override suspend fun getUserById(userId: Long): AuthenticatedUser? = withContext(ioDispatcher) {
        userDao.findById(userId)?.toAuthenticatedUser()
    }

    private fun UserEntity.toAuthenticatedUser(): AuthenticatedUser = AuthenticatedUser(
        id = id,
        displayName = displayName,
        email = email
    )
}
