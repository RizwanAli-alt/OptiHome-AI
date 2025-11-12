package com.example.optihome.ai.presentation.ui.auth


import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.repository.AuthRepository
import com.example.optihome.ai.security.BiometricManager
import com.example.optihome.ai.security.BiometricResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for Authentication screens
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val errorMessage: String? = null,
    val userId: Long? = null,
    val userEmail: String? = null,
    val displayName: String? = null
)

/**
 * ViewModel for Authentication
 * Follows MVVM pattern as per SRS
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val biometricManager: BiometricManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun register(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = authRepository.register(email, password, displayName)) {
                is NetworkResult.Success -> {
                    Timber.d("Registration successful")
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isAuthenticated = true,
                        userId = result.data.id,
                        userEmail = result.data.email,
                        displayName = result.data.displayName
                    )
                }
                is NetworkResult.Error -> {
                    Timber.e("Registration failed: ${result.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is NetworkResult.Loading -> {
                    // Already handled above
                }
            }
        }
    }

    /**
     * User login with email/password
     * SRS: AUTH-FR-01
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = authRepository.login(email, password)) {
                is NetworkResult.Success -> {
                    Timber.d("Login successful")
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isAuthenticated = true,
                        userId = result.data.id,
                        userEmail = result.data.email,
                        displayName = result.data.displayName
                    )
                }
                is NetworkResult.Error -> {
                    Timber.e("Login failed: ${result.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is NetworkResult.Loading -> {
                    // Already handled above
                }
            }
        }
    }

    /**
     * Biometric login
     * SRS: AUTH-FR-02
     */
    fun loginWithBiometric(email: String, activity: FragmentActivity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                val biometricResult = biometricManager.authenticate(activity)
                when (biometricResult) {
                    is BiometricResult.Success -> {
                        // Biometric success, now get stored credentials and login
                        val user = authRepository.getUserByEmail(email)
                        if (user != null) {
                            // For biometric login, we assume credentials are stored securely
                            // In a real implementation, you'd decrypt stored credentials
                            Timber.d("Biometric authentication successful for: $email")
                            _uiState.value = AuthUiState(
                                isLoading = false,
                                isAuthenticated = true,
                                userId = user.id,
                                userEmail = user.email,
                                displayName = user.displayName
                            )
                        } else {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "User not found"
                            )
                        }
                    }
                    is BiometricResult.Error -> {
                        Timber.e("Biometric authentication failed: ${biometricResult.errorMessage}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = biometricResult.errorMessage
                        )
                    }
                    is BiometricResult.Cancelled -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Biometric authentication cancelled"
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Biometric login error")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Biometric authentication failed"
                )
            }
        }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * Logout
     */
    fun logout() {
        _uiState.value = AuthUiState()
        Timber.d("User logged out")
    }
}


