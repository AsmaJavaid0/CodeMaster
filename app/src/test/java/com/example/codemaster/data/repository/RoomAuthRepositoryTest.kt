package com.example.codemaster.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.codemaster.data.local.UserDao
import com.example.codemaster.data.local.UserEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoomAuthRepositoryTest {

    private class FakeUserDao : UserDao {
        private val users = mutableListOf<UserEntity>()
        private var nextId = 1L

        override suspend fun insertUser(user: UserEntity): Long {
            if (users.any { it.email == user.email }) {
                throw SQLiteConstraintException("UNIQUE constraint failed: users.email")
            }
            val saved = user.copy(id = nextId++)
            users.add(saved)
            return saved.id
        }

        override suspend fun findByEmail(normalizedEmail: String): UserEntity? =
            users.firstOrNull { it.email == normalizedEmail }

        override suspend fun findById(userId: Long): UserEntity? =
            users.firstOrNull { it.id == userId }

        override suspend fun updatePasswordByEmail(
            normalizedEmail: String,
            passwordHash: String,
            passwordSalt: String
        ): Int {
            val index = users.indexOfFirst { it.email == normalizedEmail }
            if (index == -1) return 0
            users[index] = users[index].copy(
                passwordHash = passwordHash,
                passwordSalt = passwordSalt
            )
            return 1
        }
    }

    private fun createRepo(): RoomAuthRepository =
        RoomAuthRepository(FakeUserDao(), UnconfinedTestDispatcher())

    @Test
    fun signUpAndSignIn_succeedsWithNormalizedEmailAndTrimmedName() = runTest {
        val repo = createRepo()

        val signUpResult = repo.signUp("  Sara Ali  ", "  Sara@Example.COM ", "pass123")
        assertTrue(signUpResult is AuthResult.Success)
        val createdUser = (signUpResult as AuthResult.Success).user
        assertEquals("Sara Ali", createdUser.displayName)
        assertEquals("sara@example.com", createdUser.email)

        val signInResult = repo.signIn("sara@example.com", "pass123")
        assertTrue(signInResult is AuthResult.Success)
        assertEquals(createdUser.id, (signInResult as AuthResult.Success).user.id)
    }

    @Test
    fun signUp_rejectsDuplicateEmail() = runTest {
        val repo = createRepo()

        assertTrue(repo.signUp("Ali", "ali@example.com", "pass123") is AuthResult.Success)
        val duplicate = repo.signUp("Ali Two", "ALI@example.com", "other123")

        assertTrue(duplicate is AuthResult.Error)
        assertTrue((duplicate as AuthResult.Error).message.contains("already exists"))
    }

    @Test
    fun signIn_rejectsWrongPasswordAndUnknownEmail() = runTest {
        val repo = createRepo()
        repo.signUp("Hadi", "hadi@example.com", "secret1")

        val wrongPassword = repo.signIn("hadi@example.com", "wrong1")
        assertTrue(wrongPassword is AuthResult.Error)

        val missingUser = repo.signIn("missing@example.com", "secret1")
        assertTrue(missingUser is AuthResult.Error)
    }

    @Test
    fun resetPassword_updatesStoredHashAndAllowsNewLogin() = runTest {
        val repo = createRepo()
        repo.signUp("Liza", "liza@example.com", "oldPass1")

        val resetMissing = repo.resetPassword("nobody@example.com", "newPass1")
        assertTrue(resetMissing is AuthResult.Error)

        val resetResult = repo.resetPassword("LIZA@example.com", "newPass1")
        assertTrue(resetResult is AuthResult.Success)

        assertTrue(repo.signIn("liza@example.com", "oldPass1") is AuthResult.Error)
        assertTrue(repo.signIn("liza@example.com", "newPass1") is AuthResult.Success)
    }

    @Test
    fun getUserById_returnsSavedUserOrNull() = runTest {
        val repo = createRepo()
        val created = (repo.signUp("Ali", "ali@example.com", "pass123") as AuthResult.Success).user

        assertNotNull(repo.getUserById(created.id))
        assertNull(repo.getUserById(999L))
    }
}
