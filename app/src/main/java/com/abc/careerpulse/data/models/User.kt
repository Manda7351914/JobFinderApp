package com.abc.careerpulse.data.models

import java.util.Date

data class User(
    val id: String = "",
    val email: String = "",
    val username: String = "",
    val fullName: String = "",
    val userType: UserType = UserType.JOB_SEEKER,
    val phone: String = "",
    val profileImage: String = "",
    val skills: List<String> = emptyList(),
    val experience: String = "",
    val education: String = "",
    val location: String = "",
    val companyName: String = "", // For employers
    val companyDescription: String = "", // For employers
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    enum class UserType {
        JOB_SEEKER,
        EMPLOYER,
        ADMIN
    }

    companion object {
        const val COLLECTION_NAME = "users"
    }
}