package com.abc.careerpulse.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abc.careerpulse.data.models.Job
import com.abc.careerpulse.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<Job>>(emptyList())
    val searchResults: StateFlow<List<Job>> = _searchResults.asStateFlow()

    private val _recentJobs = MutableStateFlow<List<Job>>(emptyList())
    val recentJobs: StateFlow<List<Job>> = _recentJobs.asStateFlow()

    private val _featuredJobs = MutableStateFlow<List<Job>>(emptyList())
    val featuredJobs: StateFlow<List<Job>> = _featuredJobs.asStateFlow()

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _currentFilters = MutableStateFlow(SearchFilters())
    val currentFilters: StateFlow<SearchFilters> = _currentFilters.asStateFlow()

    fun searchJobs(filters: SearchFilters = SearchFilters()) {
        viewModelScope.launch {
            _searchState.value = SearchState.Loading
            _currentFilters.value = filters

            val result = searchRepository.searchJobs(
                query = filters.query,
                category = filters.category,
                jobType = filters.jobType,
                location = filters.location,
                minSalary = filters.minSalary,
                experienceLevel = filters.experienceLevel
            )

            _searchState.value = if (result.isSuccess) {
                _searchResults.value = result.getOrDefault(emptyList())
                SearchState.Success
            } else {
                SearchState.Error(result.exceptionOrNull()?.message ?: "Search failed")
            }
        }
    }

    fun loadRecentJobs() {
        viewModelScope.launch {
            val result = searchRepository.getRecentJobs()
            if (result.isSuccess) {
                _recentJobs.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun loadFeaturedJobs() {
        viewModelScope.launch {
            val result = searchRepository.getFeaturedJobs()
            if (result.isSuccess) {
                _featuredJobs.value = result.getOrDefault(emptyList())
            }
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
        _currentFilters.value = SearchFilters()
        _searchState.value = SearchState.Idle
    }

    data class SearchFilters(
        val query: String = "",
        val category: Job.JobCategory? = null,
        val jobType: Job.JobType? = null,
        val location: String = "",
        val minSalary: Double? = null,
        val experienceLevel: String = "",
        val sortBy: SortBy = SortBy.DATE_DESC
    ) {
        enum class SortBy {
            DATE_DESC,
            DATE_ASC,
            SALARY_DESC,
            SALARY_ASC,
            RELEVANCE
        }

        val hasFilters: Boolean
            get() = query.isNotBlank() || category != null || jobType != null ||
                    location.isNotBlank() || minSalary != null || experienceLevel.isNotBlank()
    }

    sealed class SearchState {
        object Idle : SearchState()
        object Loading : SearchState()
        object Success : SearchState()
        data class Error(val message: String) : SearchState()
    }
}