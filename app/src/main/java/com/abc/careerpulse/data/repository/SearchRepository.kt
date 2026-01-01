package com.abc.careerpulse.data.repository

import com.abc.careerpulse.data.models.Job
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class SearchRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    suspend fun searchJobs(
        query: String = "",
        category: Job.JobCategory? = null,
        jobType: Job.JobType? = null,
        location: String = "",
        minSalary: Double? = null,
        experienceLevel: String = ""
    ): Result<List<Job>> {
        return try {
            var firestoreQuery = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("isActive", true)
                .orderBy("postedDate", Query.Direction.DESCENDING)

            // Apply filters if provided
            category?.let {
                firestoreQuery = firestoreQuery.whereEqualTo("category", it.name)
            }

            jobType?.let {
                firestoreQuery = firestoreQuery.whereEqualTo("jobType", it.name)
            }

            val querySnapshot = firestoreQuery.get().await()

            var jobs = querySnapshot.documents.mapNotNull { document ->
                Job.fromFirebase(document.data ?: emptyMap()) // FIXED: Use fromFirebase instead of toObject
            }

            // Apply additional filters in memory (Firestore limitations)
            if (query.isNotBlank()) {
                jobs = jobs.filter { job ->
                    job.title.contains(query, ignoreCase = true) ||
                            job.companyName.contains(query, ignoreCase = true) ||
                            job.description.contains(query, ignoreCase = true) ||
                            job.requirements.any { it.contains(query, ignoreCase = true) }
                }
            }

            if (location.isNotBlank()) {
                jobs = jobs.filter { job ->
                    job.location.contains(location, ignoreCase = true)
                }
            }

            if (experienceLevel.isNotBlank()) {
                jobs = jobs.filter { job ->
                    job.experienceLevel.contains(experienceLevel, ignoreCase = true)
                }
            }

            // Parse salary and filter (assuming salary format like "$50,000 - $70,000")
            minSalary?.let { min ->
                jobs = jobs.filter { job ->
                    try {
                        val salaryText = job.salary.replace("[^\\d.-]".toRegex(), "")
                        if (salaryText.contains("-")) {
                            val range = salaryText.split("-")
                            val minRange = range[0].toDoubleOrNull() ?: 0.0
                            minRange >= min
                        } else {
                            val salary = salaryText.toDoubleOrNull() ?: 0.0
                            salary >= min
                        }
                    } catch (e: Exception) {
                        true // If salary parsing fails, include the job
                    }
                }
            }

            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecentJobs(limit: Int = 20): Result<List<Job>> {
        return try {
            val querySnapshot = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("isActive", true)
                .orderBy("postedDate", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val jobs = querySnapshot.documents.mapNotNull { document ->
                Job.fromFirebase(document.data ?: emptyMap()) // FIXED: Use fromFirebase
            }
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFeaturedJobs(limit: Int = 10): Result<List<Job>> {
        return try {
            val querySnapshot = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("isActive", true)
                .whereGreaterThan("applicationsCount", 10) // Jobs with more than 10 applications
                .orderBy("applicationsCount", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val jobs = querySnapshot.documents.mapNotNull { document ->
                Job.fromFirebase(document.data ?: emptyMap()) // FIXED: Use fromFirebase
            }
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJobsByCompany(companyId: String): Result<List<Job>> {
        return try {
            val querySnapshot = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("companyId", companyId)
                .whereEqualTo("isActive", true)
                .orderBy("postedDate", Query.Direction.DESCENDING)
                .get()
                .await()

            val jobs = querySnapshot.documents.mapNotNull { document ->
                Job.fromFirebase(document.data ?: emptyMap()) // FIXED: Use fromFirebase
            }
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJobsByCategory(category: Job.JobCategory): Result<List<Job>> {
        return try {
            val querySnapshot = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("category", category.name)
                .whereEqualTo("isActive", true)
                .orderBy("postedDate", Query.Direction.DESCENDING)
                .get()
                .await()

            val jobs = querySnapshot.documents.mapNotNull { document ->
                Job.fromFirebase(document.data ?: emptyMap())
            }
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}