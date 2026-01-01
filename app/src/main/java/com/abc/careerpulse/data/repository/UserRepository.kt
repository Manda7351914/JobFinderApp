package com.abc.careerpulse.data.repository

import com.abc.careerpulse.data.models.User
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    suspend fun updateUserProfile(user: User): Result<Unit> {
        return try {
            val updatedUser = user.copy(updatedAt = java.util.Date())
            db.collection(User.COLLECTION_NAME)
                .document(user.id)
                .set(updatedUser)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveJob(userId: String, jobId: String): Result<Unit> {
        return try {
            db.collection("saved_jobs")
                .document("${userId}_$jobId")
                .set(mapOf(
                    "userId" to userId,
                    "jobId" to jobId,
                    "savedAt" to Timestamp.now()
                ))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unsaveJob(userId: String, jobId: String): Result<Unit> {
        return try {
            db.collection("saved_jobs")
                .document("${userId}_$jobId")
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSavedJobIds(userId: String): Result<List<String>> {
        return try {
            val querySnapshot = db.collection("saved_jobs")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val jobIds = querySnapshot.documents.mapNotNull { it.getString("jobId") }
            Result.success(jobIds)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun isJobSaved(userId: String, jobId: String): Boolean {
        return try {
            val document = db.collection("saved_jobs")
                .document("${userId}_$jobId")
                .get()
                .await()

            document.exists()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getUserById(userId: String): Result<User> {
        return try {
            val document = db.collection(User.COLLECTION_NAME)
                .document(userId)
                .get()
                .await()

            if (document.exists()) {
                val user = document.toObject(User::class.java)
                Result.success(user!!)
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
}