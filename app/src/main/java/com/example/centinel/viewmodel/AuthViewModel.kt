package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.UserRepository
import com.example.centinel.data.sync.CloudSyncManager
import com.example.centinel.util.DefaultDataSeeder
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    // Form State
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmPassword: String = "",
    val confirmPasswordError: String? = null,
    val errorMessage: String? = null,

    // Process State
    val isLoading: Boolean = false,
    val isSigningOut: Boolean = false,
    val isDeleting: Boolean = false,
    val isSyncing: Boolean = false,
    val isSuccess: Boolean = false,
    val successMessage: String? = null
)

sealed class AuthEvent {
    data class ShowToast(val message: String) : AuthEvent()
    data class ShowToastAndNavigate(val message: String) : AuthEvent()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val cloudSyncManager: CloudSyncManager,
    private val defaultDataSeeder: DefaultDataSeeder
) : ViewModel() {

    private val _event = MutableSharedFlow<AuthEvent>()
    val event = _event.asSharedFlow()

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }

    // Form updates

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null) }

    fun onConfirmPasswordChange(value: String) =
        _state.update { it.copy(confirmPassword = value, confirmPasswordError = null) }

    // Validation

    private fun getPasswordValidationError(password: String): String? {

        if (password.length < 8)
            return "Password must be at least 8 characters"

        if (!password.any { it.isUpperCase() })
            return "Password must have at least 1 uppercase letter"

        if (!password.any { it.isLowerCase() })
            return "Password must have at least 1 lowercase letter"

        if (!password.any { it.isDigit() })
            return "Password must have at least 1 number"

        if (!password.any { !it.isLetterOrDigit() })
            return "Password must have at least 1 special character"

        return null
    }

    private fun validateSignUp(): Boolean {

        val s = _state.value
        var valid = true

        fun error(update: AuthState.() -> AuthState) {
            valid = false
            _state.update { it.update() }
        }

        // Email
        if (s.email.isBlank())
            error { copy(emailError = "Email is required") }
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches())
            error { copy(emailError = "Invalid email format") }

        // Password strength
        if (s.password.isBlank())
            error { copy(passwordError = "Password is required") }
        else {
            val passError = getPasswordValidationError(s.password)
            if (passError != null)
                error { copy(passwordError = passError) }
        }

        // Confirm password
        if (s.confirmPassword.isBlank())
            error { copy(confirmPasswordError = "Please re-enter your password") }
        else if (s.confirmPassword != s.password)
            error { copy(confirmPasswordError = "Passwords do not match") }

        return valid
    }

    private fun validateSignIn(): Boolean {

        val s = _state.value
        var valid = true

        fun error(update: AuthState.() -> AuthState) {
            valid = false
            _state.update { it.update() }
        }

        if (s.email.isBlank())
            error { copy(emailError = "Email is required") }
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches())
            error { copy(emailError = "Invalid email format") }

        if (s.password.isBlank())
            error { copy(passwordError = "Password is required") }

        return valid
    }

    private fun validateResetPassword(): Boolean {

        val s = _state.value
        var valid = true

        fun error(update: AuthState.() -> AuthState) {
            valid = false
            _state.update { it.update() }
        }

        if (s.email.isBlank())
            error { copy(emailError = "Email is required") }
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches())
            error { copy(emailError = "Invalid email format") }

        return valid
    }

    // Sign Up

    fun signUp() {

        if (!validateSignUp()) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val isNewUser = authRepository.signUp(
                    _state.value.email,
                    _state.value.password
                )

                if (isNewUser) {
                    val uid = authRepository.getCurrentUserId()
                        ?: error("UID missing after signup")


                    defaultDataSeeder.seed(uid, _state.value.email)
                }

                delay(500)

                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "You have successfully signed up!",
                        isSuccess = true
                    )
                }

            } catch (e: Exception) {

                val message = when (e) {
                    is FirebaseAuthUserCollisionException ->
                        "An account with this email already exists."
                    else ->
                        "Sign up failed. Please try again."
                }

                _state.update {
                    it.copy(isLoading = false, errorMessage = message)
                }
            }
        }
    }


    // Sign In

    fun signIn() {

        if (!validateSignIn()) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                authRepository.signIn(
                    _state.value.email,
                    _state.value.password
                )

                val uid = authRepository.getCurrentUserId()
                    ?: error("UID missing after sign in")

                val email = authRepository.getCurrentUserEmail()
                    ?: error("Email missing after Google sign in")

                val exists = userRepository.userExists(uid)

                if (!exists) {
                    // Restore wallets from cloud
                    cloudSyncManager.restoreAll(uid, email)
                }

                delay(500)

                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "You have successfully signed in!",
                        isSuccess = true
                    )
                }

            } catch (e: Exception) {

                val message = when (e) {
                    is FirebaseAuthInvalidUserException ->
                        "Invalid email or password."

                    is FirebaseAuthInvalidCredentialsException ->
                        "Invalid email or password."

                    else ->
                        "Sign in failed. Please try again."
                }

                _state.update {
                    it.copy(isLoading = false, errorMessage = message)
                }
            }
        }
    }

    // Reset Password

    fun resetPassword() {

        if (!validateResetPassword()) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                authRepository.sendPasswordReset(_state.value.email)

            } catch (_: Exception) {
                // Intentionally ignore errors
            }

            // Always show success regardless
            _state.update { it.copy(isLoading = false, isSuccess = true) }
        }
    }

    // Sign Out

    fun signOut() {
        viewModelScope.launch {
            _state.update { it.copy(isSigningOut = true) }

            authRepository.signOut()

            delay(500)

            _state.update { it.copy(isSigningOut = false) }
            _event.emit(
                AuthEvent.ShowToastAndNavigate(
                    "You have successfully signed out!"
                )
            )
        }
    }

    // Delete Account

    fun deleteAccount() {
        viewModelScope.launch {
            try {

                _state.update { it.copy(isDeleting = true, errorMessage = null) }

                val uid = authRepository.getCurrentUserId()
                    ?: error("User not logged in")

                // Delete Firebase account
                authRepository.deleteAccount()

                // Delete local DB data
                userRepository.deleteUserById(uid)

                _state.update { it.copy(isDeleting = false) }
                _event.emit(
                    AuthEvent.ShowToastAndNavigate(
                        "Account successfully deleted."
                    )
                )

            } catch (e: FirebaseAuthRecentLoginRequiredException) {

                _state.update { it.copy(isDeleting = false) }

                _event.emit(
                    AuthEvent.ShowToast(
                        "Please sign in again before deleting your account."
                    )
                )

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isDeleting = false,
                        errorMessage = e.message
                    )
                }
            }
        }
    }

    fun clearSuccessFlag() {
        _state.update {
            it.copy(
                isSuccess = false,
                successMessage = null
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    // Google sign-in

    fun signInWithGoogle(idToken: String) {

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {

                val isNewUser = authRepository.signInWithGoogle(idToken)

                val uid = authRepository.getCurrentUserId()
                    ?: error("UID missing after Google sign in")

                val email = authRepository.getCurrentUserEmail()
                    ?: error("Email missing after Google sign in")

                if (isNewUser) {
                    defaultDataSeeder.seed(uid, email)
                } else {
                    val exists = userRepository.userExists(uid)
                    if (!exists) {
                        cloudSyncManager.restoreAll(uid, email)
                    }
                }

                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Signed in with Google successfully!",
                        isSuccess = true
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Google sign in failed."
                    )
                }
            }
        }
    }

    // Manual Data Sync
    fun syncData() {
        viewModelScope.launch {
            try {

                _state.update { it.copy(isSyncing = true) }

                val uid = authRepository.getCurrentUserId()
                    ?: error("User not logged in")

                val email = authRepository.getCurrentUserEmail()
                    ?: error("Email missing")

                cloudSyncManager.restoreAll(uid, email)

                delay(500)

                _state.update { it.copy(isSyncing = false) }

                _event.emit(
                    AuthEvent.ShowToast(
                        "Data synced successfully!"
                    )
                )

            } catch (e: Exception) {

                _state.update { it.copy(isSyncing = false) }

                _event.emit(
                    AuthEvent.ShowToast(
                        "Sync failed. Please try again."
                    )
                )
            }
        }
    }
}