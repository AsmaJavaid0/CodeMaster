package com.example.codemaster.ui.auth

import com.example.codemaster.data.repository.AuthRepository
import com.example.codemaster.data.repository.AuthResult
import com.example.codemaster.data.repository.AuthenticatedUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeAuthRepository(
        private val signInHandler: (String, String) -> AuthResult = { _, _ ->
            AuthResult.Success(AuthenticatedUser(1L, "Ali", "ali@example.com"))
        }
    ) : AuthRepository {
        var signInCalls = 0

        override suspend fun signUp(displayName: String, email: String, password: String): AuthResult =
            error("Not used")

        override suspend fun signIn(email: String, password: String): AuthResult {
            signInCalls++
            return signInHandler(email, password)
        }

        override suspend fun resetPassword(email: String, newPassword: String): AuthResult =
            AuthResult.Success(AuthenticatedUser(1L, "Ali", email))

        override suspend fun getUserById(userId: Long): AuthenticatedUser? = null
    }

    @Test
    fun submitSignIn_withInvalidInputs_setsFieldErrorsAndDoesNotCallRepository() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = SignInViewModel(repo)

        viewModel.onEmailChange("bad-email")
        viewModel.onPasswordChange("")
        viewModel.submitSignIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
        assertNull(state.authenticatedUser)
        assertEquals(0, repo.signInCalls)
    }

    @Test
    fun submitSignIn_whenRepositorySucceeds_emitsAuthenticatedUser() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = SignInViewModel(repo)

        viewModel.onEmailChange("ali@example.com")
        viewModel.onPasswordChange("secret1")
        viewModel.submitSignIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, repo.signInCalls)
        assertEquals("Ali", state.authenticatedUser?.displayName)
        assertNull(state.authError)
    }

    @Test
    fun submitSignIn_whenRepositoryFails_setsAuthError() = runTest {
        val repo = FakeAuthRepository { _, _ -> AuthResult.Error("Invalid email or password.") }
        val viewModel = SignInViewModel(repo)

        viewModel.onEmailChange("ali@example.com")
        viewModel.onPasswordChange("wrongpass")
        viewModel.submitSignIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.authenticatedUser)
        assertEquals("Invalid email or password.", state.authError)
    }
}
