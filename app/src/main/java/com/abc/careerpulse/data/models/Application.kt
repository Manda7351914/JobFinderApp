// data/models/Application.kt
package com.abc.careerpulse.data.models

import com.google.firebase.firestore.PropertyName

enum class ApplicationStatus {
    PENDING,
    REVIEWED,
    SHORTLISTED,
    REJECTED,
    ACCEPTED
}

data class Application(
    @PropertyName("id")
    val id: String = "",

    @PropertyName("jobId")
    val jobId: String = "",

    @PropertyName("jobTitle")
    val jobTitle: String = "",

    @PropertyName("applicantId")
    val applicantId: String = "",

    @PropertyName("applicantName")
    val applicantName: String = "",

    @PropertyName("applicantEmail")
    val applicantEmail: String = "",

    @PropertyName("resumeUrl")
    val resumeUrl: String = "",

    @PropertyName("coverLetter")
    val coverLetter: String = "",

    @PropertyName("status")
    val status: ApplicationStatus = ApplicationStatus.PENDING,

    @PropertyName("appliedDate")
    val appliedDate: String = "",

    @PropertyName("notes")
    val notes: String = ""
) {
    companion object {
        const val COLLECTION_NAME = "applications"
    }
}