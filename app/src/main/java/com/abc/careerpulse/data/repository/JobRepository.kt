package com.abc.careerpulse.data.repository

import com.abc.careerpulse.data.models.Job
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class JobRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    suspend fun createJob(job: Job): Result<String> {
        return try {
            val document = db.collection(Job.COLLECTION_NAME).document()
            val jobWithId = job.copy(id = document.id)
            document.set(jobWithId).await()
            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateJob(job: Job): Result<Unit> {
        return try {
            db.collection(Job.COLLECTION_NAME)
                .document(job.id)
                .set(job)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteJob(jobId: String): Result<Unit> {
        return try {
            db.collection(Job.COLLECTION_NAME)
                .document(jobId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJob(jobId: String): Result<Job> {
        return try {
            val document = db.collection(Job.COLLECTION_NAME)
                .document(jobId)
                .get()
                .await()

            if (document.exists()) {
                val job = document.toObject(Job::class.java)
                Result.success(job!!)
            } else {
                Result.failure(Exception("Job not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJobsByEmployer(companyId: String): Result<List<Job>> {
        return try {
            val querySnapshot = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("companyId", companyId)
                .whereEqualTo("isActive", true)
                .orderBy("postedDate", Query.Direction.DESCENDING)
                .get()
                .await()

            val jobs = querySnapshot.documents.mapNotNull { it.toObject(Job::class.java) }
            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllJobs(
        category: Job.JobCategory? = null,
        jobType: Job.JobType? = null,
        location: String? = null,
        searchQuery: String? = null
    ): Result<List<Job>> {
        return try {
            var query = db.collection(Job.COLLECTION_NAME)
                .whereEqualTo("isActive", true)
                .orderBy("postedDate", Query.Direction.DESCENDING)

            category?.let {
                query = query.whereEqualTo("category", it)
            }

            jobType?.let {
                query = query.whereEqualTo("jobType", it)
            }

            val querySnapshot = query.get().await()

            var jobs = querySnapshot.documents.mapNotNull { it.toObject(Job::class.java) }

            // Apply location filter in memory if provided
            location?.let { loc ->
                if (loc.isNotEmpty()) {
                    jobs = jobs.filter { it.location.contains(loc, ignoreCase = true) }
                }
            }

            // Apply search filter in memory if provided
            searchQuery?.let { query ->
                if (query.isNotEmpty()) {
                    jobs = jobs.filter {
                        it.title.contains(query, ignoreCase = true) ||
                                it.companyName.contains(query, ignoreCase = true) ||
                                it.description.contains(query, ignoreCase = true)
                    }
                }
            }

            Result.success(jobs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJobCategories(): Result<List<Job.JobCategory>> {
        return try {
            Result.success(Job.JobCategory.values().toList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}