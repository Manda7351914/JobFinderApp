package com.abc.careerpulse.data.repository

import com.abc.careerpulse.data.models.Application
import com.abc.careerpulse.data.models.ApplicationStatus
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ApplicationRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    suspend fun applyForJob(application: Application): Result<String> {
        return try {
            // Check if already applied
            val existingQuery = db.collection(Application.COLLECTION_NAME)
                .whereEqualTo("jobId", application.jobId)
                .whereEqualTo("applicantId", application.applicantId)
                .get()
                .await()

            if (!existingQuery.isEmpty) {
                return Result.failure(Exception("You have already applied for this job"))
            }

            val document = db.collection(Application.COLLECTION_NAME).document()
            val applicationWithId = application.copy(id = document.id)
            document.set(applicationWithId).await()

            // Increment application count in job
            db.collection("jobs")
                .document(application.jobId)
                .update("applicationsCount", FieldValue.increment(1))
                .await()

            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getApplicationsByJob(jobId: String): Result<List<Application>> {
        return try {
            val querySnapshot = db.collection(Application.COLLECTION_NAME)
                .whereEqualTo("jobId", jobId)
                .orderBy("appliedDate", Query.Direction.DESCENDING)
                .get()
                .await()

            val applications = querySnapshot.documents.mapNotNull {
                it.toObject(Application::class.java)?.copy(id = it.id)
            }
            Result.success(applications)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getApplicationsByApplicant(applicantId: String): Result<List<Application>> {
        return try {
            val querySnapshot = db.collection(Application.COLLECTION_NAME)
                .whereEqualTo("applicantId", applicantId)
                .orderBy("appliedDate", Query.Direction.DESCENDING)
                .get()
                .await()

            val applications = querySnapshot.documents.mapNotNull {
                it.toObject(Application::class.java)?.copy(id = it.id)
            }
            Result.success(applications)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateApplicationStatus(
        applicationId: String,
        status: ApplicationStatus,
        notes: String = ""
    ): Result<Unit> {
        return try {
            db.collection(Application.COLLECTION_NAME)
                .document(applicationId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "notes" to notes
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hasApplied(jobId: String, applicantId: String): Boolean {
        return try {
            val querySnapshot = db.collection(Application.COLLECTION_NAME)
                .whereEqualTo("jobId", jobId)
                .whereEqualTo("applicantId", applicantId)
                .get()
                .await()

            !querySnapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getApplicationById(applicationId: String): Result<Application> {
        return try {
            val document = db.collection(Application.COLLECTION_NAME)
                .document(applicationId)
                .get()
                .await()

            if (document.exists()) {
                val application = document.toObject(Application::class.java)
                Result.success(application!!.copy(id = document.id))
            } else {
                Result.failure(Exception("Application not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}