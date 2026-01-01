// data/models/Job.kt
package com.abc.careerpulse.data.models

import com.google.firebase.firestore.PropertyName
import java.util.Date

data class Job(
    @PropertyName("id")
    val id: String = "",

    @PropertyName("title")
    val title: String = "",

    @PropertyName("companyName")
    val companyName: String = "",

    @PropertyName("companyId")
    val companyId: String = "",

    @PropertyName("location")
    val location: String = "",

    @PropertyName("jobType")
    val jobType: String = "", // Using String instead of enum

    @PropertyName("salary")
    val salary: String = "",

    @PropertyName("description")
    val description: String = "",

    @PropertyName("requirements")
    val requirements: String = "", // Using String instead of List

    @PropertyName("postedDate")
    val postedDate: String = "", // Using String instead of Date

    @PropertyName("applicationsCount")
    val applicationsCount: Int = 0,

    @PropertyName("category")
    val category: String = "", // Using String instead of enum

    @PropertyName("experienceLevel")
    val experienceLevel: String = ""
)