package com.abc.careerpulse.presentation.navigation

sealed class Screen(val route: String) {
    // Authentication Screens
    object Login : Screen("login")
    object Signup : Screen("signup")
    object ForgotPassword : Screen("forgot_password")

    // Main Screens
    object Main : Screen("main")
    object Profile : Screen("profile")

    // Job Seeker Screens
    object JobDetail : Screen("job_detail")
    object Search : Screen("search")
    object AppliedJobs : Screen("applied_jobs")

    // Employer Screens
    object PostJob : Screen("post_job")
    object EmployerJobs : Screen("employer_jobs")
    object Applications : Screen("applications/{jobId}") {
        fun createRoute(jobId: String) = "applications/$jobId"
    }

    // Common Screens
    object SavedJobs : Screen("saved_jobs")
}