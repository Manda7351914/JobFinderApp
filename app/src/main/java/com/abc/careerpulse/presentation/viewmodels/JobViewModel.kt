package com.abc.careerpulse.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abc.careerpulse.data.models.Job
import com.abc.careerpulse.data.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JobViewModel @Inject constructor(
    private val jobRepository: JobRepository
) : ViewModel() {

    private val _jobs = MutableStateFlow<List<Job>>(emptyList())
    val jobs: StateFlow<List<Job>> = _jobs.asStateFlow()

    private val _employerJobs = MutableStateFlow<List<Job>>(emptyList())
    val employerJobs: StateFlow<List<Job>> = _employerJobs.asStateFlow()

    private val _selectedJob = MutableStateFlow<Job?>(null)
    val selectedJob: StateFlow<Job?> = _selectedJob.asStateFlow()

    private val _categories = MutableStateFlow<List<Job.JobCategory>>(emptyList())
    val categories: StateFlow<List<Job.JobCategory>> = _categories.asStateFlow()

    private val _jobState = MutableStateFlow<JobState>(JobState.Idle)
    val jobState: StateFlow<JobState> = _jobState.asStateFlow()

    fun loadAllJobs(
        category: Job.JobCategory? = null,
        jobType: Job.JobType? = null,
        location: String? = null,
        searchQuery: String? = null
    ) {
        viewModelScope.launch {
            _jobState.value = JobState.Loading
            val result = jobRepository.getAllJobs(category, jobType, location, searchQuery)
            _jobState.value = if (result.isSuccess) {
                _jobs.value = result.getOrDefault(emptyList())
                JobState.Success
            } else {
                JobState.Error(result.exceptionOrNull()?.message ?: "Failed to load jobs")
            }
        }
    }

    fun loadEmployerJobs(companyId: String) {
        viewModelScope.launch {
            _jobState.value = JobState.Loading
            val result = jobRepository.getJobsByEmployer(companyId)
            _jobState.value = if (result.isSuccess) {
                _employerJobs.value = result.getOrDefault(emptyList())
                JobState.Success
            } else {
                JobState.Error(result.exceptionOrNull()?.message ?: "Failed to load jobs")
            }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            val result = jobRepository.getJobCategories()
            if (result.isSuccess) {
                _categories.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun createJob(job: Job) {
        viewModelScope.launch {
            _jobState.value = JobState.Loading
            val result = jobRepository.createJob(job)
            _jobState.value = if (result.isSuccess) {
                JobState.Success
            } else {
                JobState.Error(result.exceptionOrNull()?.message ?: "Failed to create job")
            }
        }
    }

    fun updateJob(job: Job) {
        viewModelScope.launch {
            _jobState.value = JobState.Loading
            val result = jobRepository.updateJob(job)
            _jobState.value = if (result.isSuccess) {
                JobState.Success
            } else {
                JobState.Error(result.exceptionOrNull()?.message ?: "Failed to update job")
            }
        }
    }

    fun deleteJob(jobId: String) {
        viewModelScope.launch {
            _jobState.value = JobState.Loading
            val result = jobRepository.deleteJob(jobId)
            _jobState.value = if (result.isSuccess) {
                JobState.Success
            } else {
                JobState.Error(result.exceptionOrNull()?.message ?: "Failed to delete job")
            }
        }
    }

    fun selectJob(job: Job?) {
        _selectedJob.value = job
    }

    // Add this function for selecting job by ID
    suspend fun selectJobById(jobId: String) {
        val result = jobRepository.getJob(jobId)
        if (result.isSuccess) {
            selectJob(result.getOrNull())
        }
    }

    sealed class JobState {
        object Idle : JobState()
        object Loading : JobState()
        object Success : JobState()
        data class Error(val message: String) : JobState()
    }
}