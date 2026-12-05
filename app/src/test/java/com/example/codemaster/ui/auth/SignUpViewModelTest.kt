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
class SignUpViewModelTest {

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
        private val signUpHandler: (String, String, String) -> AuthResult = { name, email, _ ->
            AuthResult.Success(AuthenticatedUser(1L, name.trim(), email.trim().lowercase()))
        }
    ) : AuthRepository {
        var signUpCalls = 0

        override suspend fun signUp(displayName: String, email: String, password: String): AuthResult {
            signUpCalls++
            return signUpHandler(displayName, email, password)
        }

        override suspend fun signIn(email: String, password: String): AuthResult = error("Not used")
        override suspend fun resetPassword(email: String, newPassword: String): AuthResult = error("Not used")
        override suspend fun getUserById(userId: Long): AuthenticatedUser? = null
    }

    @Test
    fun submitSignUp_withMismatchedPasswords_setsFieldErrorsAndSkipsRepository() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = SignUpViewModel(repo)

        viewModel.onDisplayNameChange("Sara")
        viewModel.onEmailChange("sara@example.com")
        viewModel.onPasswordChange("secret1")
        viewModel.onConfirmPasswordChange("secret2")
        viewModel.submitSignUp()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.confirmPasswordError)
        assertNull(state.authenticatedUser)
        assertEquals(0, repo.signUpCalls)
    }

    @Test
    fun submitSignUp_withValidInputs_createsUser() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = SignUpViewModel(repo)

        viewModel.onDisplayNameChange("Sara Ali")
        viewModel.onEmailChange("sara@example.com")
        viewModel.onPasswordChange("secret1")
        viewModel.onConfirmPasswordChange("secret1")
        viewModel.submitSignUp()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, repo.signUpCalls)
        assertEquals("Sara Ali", state.authenticatedUser?.displayName)
        assertNull(state.authError)
    }

    @Test
    fun submitSignUp_whenEmailAlreadyExists_setsAuthError() = runTest {
        val repo = FakeAuthRepository { _, _, _ ->
            AuthResult.Error("An account with this email already exists. Please sign in.")
        }
        val viewModel = SignUpViewModel(repo)

        viewModel.onDisplayNameChange("Sara Ali")
        viewModel.onEmailChange("sara@example.com")
        viewModel.onPasswordChange("secret1")
        viewModel.onConfirmPasswordChange("secret1")
        viewModel.submitSignUp()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.authenticatedUser)
        assertEquals(
            "An account with this email already exists. Please sign in.",
            state.authError
        )
    }
}
