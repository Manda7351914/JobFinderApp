package com.abc.careerpulse.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abc.careerpulse.data.models.User
import com.abc.careerpulse.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userData = MutableStateFlow<User?>(null)
    val userData: StateFlow<User?> = _userData.asStateFlow()

    private val _savedJobIds = MutableStateFlow<List<String>>(emptyList())
    val savedJobIds: StateFlow<List<String>> = _savedJobIds.asStateFlow()

    private val _isJobSaved = MutableStateFlow(false)
    val isJobSaved: StateFlow<Boolean> = _isJobSaved.asStateFlow()

    private val _userState = MutableStateFlow<UserState>(UserState.Idle)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    fun loadUserData(userId: String) {
        viewModelScope.launch {
            _userState.value = UserState.Loading
            val result = userRepository.getUserById(userId)
            _userState.value = if (result.isSuccess) {
                _userData.value = result.getOrNull()
                UserState.Success
            } else {
                UserState.Error(result.exceptionOrNull()?.message ?: "Failed to load user data")
            }
        }
    }

    fun updateUserProfile(user: User) {
        viewModelScope.launch {
            _userState.value = UserState.Loading
            val result = userRepository.updateUserProfile(user)
            _userState.value = if (result.isSuccess) {
                _userData.value = user
                UserState.Success
            } else {
                UserState.Error(result.exceptionOrNull()?.message ?: "Failed to update profile")
            }
        }
    }

    fun saveJob(userId: String, jobId: String) {
        viewModelScope.launch {
            val result = userRepository.saveJob(userId, jobId)
            if (result.isSuccess) {
                checkIfJobSaved(userId, jobId)
                loadSavedJobs(userId)
            }
        }
    }

    fun unsaveJob(userId: String, jobId: String) {
        viewModelScope.launch {
            val result = userRepository.unsaveJob(userId, jobId)
            if (result.isSuccess) {
                checkIfJobSaved(userId, jobId)
                loadSavedJobs(userId)
            }
        }
    }

    fun loadSavedJobs(userId: String) {
        viewModelScope.launch {
            val result = userRepository.getSavedJobIds(userId)
            if (result.isSuccess) {
                _savedJobIds.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun checkIfJobSaved(userId: String, jobId: String) {
        viewModelScope.launch {
            _isJobSaved.value = userRepository.isJobSaved(userId, jobId)
        }
    }

    sealed class UserState {
        object Idle : UserState()
        object Loading : UserState()
        object Success : UserState()
        data class Error(val message: String) : UserState()
    }
}