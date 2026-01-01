package com.abc.careerpulse.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abc.careerpulse.data.models.Application
import com.abc.careerpulse.data.models.ApplicationStatus
import com.abc.careerpulse.data.repository.ApplicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApplicationViewModel @Inject constructor(
    private val repository: ApplicationRepository
) : ViewModel() {
    private val _applications = MutableStateFlow<List<Application>>(emptyList())
    val applications: StateFlow<List<Application>> = _applications.asStateFlow()

    private val _applicantApplications = MutableStateFlow<List<Application>>(emptyList())
    val applicantApplications: StateFlow<List<Application>> = _applicantApplications.asStateFlow()

    private val _hasApplied = MutableStateFlow(false)
    val hasApplied: StateFlow<Boolean> = _hasApplied.asStateFlow()

    private val _applicationState = MutableStateFlow<Application?>(null)
    val applicationState: StateFlow<Application?> = _applicationState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun getApplicationsForJob(jobId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getApplicationsByJob(jobId).onSuccess { applications ->
                _applications.value = applications
            }
            _isLoading.value = false
        }
    }

    fun getApplicationsForApplicant(applicantId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getApplicationsByApplicant(applicantId).onSuccess { applications ->
                _applicantApplications.value = applications
            }
            _isLoading.value = false
        }
    }

    fun checkIfApplied(jobId: String, applicantId: String) {
        viewModelScope.launch {
            _hasApplied.value = repository.hasApplied(jobId, applicantId)
        }
    }

    fun applyForJob(application: Application) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.applyForJob(application).onSuccess {
                // Refresh the hasApplied status
                checkIfApplied(application.jobId, application.applicantId)

                // Add to applicant's applications
                val currentApplications = _applicantApplications.value.toMutableList()
                currentApplications.add(0, application.copy(id = it))
                _applicantApplications.value = currentApplications
            }
            _isLoading.value = false
        }
    }

    fun updateApplicationStatus(applicationId: String, status: ApplicationStatus, notes: String) {
        viewModelScope.launch {
            repository.updateApplicationStatus(applicationId, status, notes).onSuccess {
                // Update local state
                val updatedApplications = _applications.value.map { app ->
                    if (app.id == applicationId) {
                        app.copy(status = status, notes = notes)
                    } else {
                        app
                    }
                }
                _applications.value = updatedApplications

                // Update applicant applications
                val updatedApplicantApplications = _applicantApplications.value.map { app ->
                    if (app.id == applicationId) {
                        app.copy(status = status, notes = notes)
                    } else {
                        app
                    }
                }
                _applicantApplications.value = updatedApplicantApplications
            }
        }
    }

    fun setSelectedApplication(application: Application) {
        _applicationState.value = application
    }

    fun clearSelectedApplication() {
        _applicationState.value = null
    }

    fun clearApplications() {
        _applications.value = emptyList()
        _applicantApplications.value = emptyList()
        _hasApplied.value = false
    }
}