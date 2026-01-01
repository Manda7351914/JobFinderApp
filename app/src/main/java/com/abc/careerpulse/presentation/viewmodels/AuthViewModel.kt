package com.abc.careerpulse.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abc.careerpulse.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _signupState = MutableStateFlow<SignupState>(SignupState.Idle)
    val signupState: StateFlow<SignupState> = _signupState.asStateFlow()

    private val _currentUser = MutableStateFlow<com.google.firebase.auth.FirebaseUser?>(null)
    val currentUser: StateFlow<com.google.firebase.auth.FirebaseUser?> = _currentUser.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            val result = authRepository.login(email, password)
            _loginState.value = if (result.isSuccess) {
                _currentUser.value = result.getOrNull()
                LoginState.Success(result.getOrNull())
            } else {
                LoginState.Error(result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun signup(
        email: String,
        password: String,
        username: String,
        fullName: String,
        userType: com.abc.careerpulse.data.models.User.UserType
    ) {
        viewModelScope.launch {
            _signupState.value = SignupState.Loading
            val result = authRepository.signup(email, password, username, fullName, userType)
            _signupState.value = if (result.isSuccess) {
                _currentUser.value = result.getOrNull()
                SignupState.Success(result.getOrNull())
            } else {
                SignupState.Error(result.exceptionOrNull()?.message ?: "Signup failed")
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            authRepository.resetPassword(email)
        }
    }

    fun logout() {
        authRepository.logout()
        _currentUser.value = null
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            authRepository.currentUser?.let { firebaseUser ->
                _currentUser.value = firebaseUser
            }
        }
    }

    sealed class LoginState {
        object Idle : LoginState()
        object Loading : LoginState()
        data class Success(val user: com.google.firebase.auth.FirebaseUser?) : LoginState()
        data class Error(val message: String) : LoginState()
    }

    sealed class SignupState {
        object Idle : SignupState()
        object Loading : SignupState()
        data class Success(val user: com.google.firebase.auth.FirebaseUser?) : SignupState()
        data class Error(val message: String) : SignupState()
    }
}