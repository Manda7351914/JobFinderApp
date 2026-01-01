package com.abc.careerpulse.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abc.careerpulse.presentation.screens.MainScreen
import com.abc.careerpulse.presentation.screens.auth.ForgotPasswordScreen
import com.abc.careerpulse.presentation.screens.auth.LoginScreen
import com.abc.careerpulse.presentation.screens.auth.SignupScreen
import com.abc.careerpulse.presentation.screens.common.ProfileScreen
import com.abc.careerpulse.presentation.screens.common.SavedJobsScreen
import com.abc.careerpulse.presentation.screens.employer.ApplicationsScreen
import com.abc.careerpulse.presentation.screens.employer.EmployerJobsScreen
import com.abc.careerpulse.presentation.screens.employer.PostJobScreen
import com.abc.careerpulse.presentation.screens.jobseeker.AppliedJobsScreen
import com.abc.careerpulse.presentation.screens.jobseeker.JobDetailScreen
import com.abc.careerpulse.presentation.screens.jobseeker.SearchScreen
import com.abc.careerpulse.presentation.viewmodels.AuthViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val auth = Firebase.auth
    val currentUser = auth.currentUser

    // Use context for Firebase initialization if needed
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = if (currentUser != null) Screen.Main.route else Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(Screen.Signup.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            SignupScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(Screen.ForgotPassword.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            ForgotPasswordScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(Screen.Main.route) {
            MainScreen(
                navController = navController,
                userId = currentUser?.uid ?: ""
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }

        composable(Screen.JobDetail.route) {
            // Get current user info from Firebase
            val userId = currentUser?.uid ?: ""
            val userName = currentUser?.displayName ?: "User"
            val userEmail = currentUser?.email ?: ""

            JobDetailScreen(
                navController = navController,
                userId = userId,
                userName = userName,
                userEmail = userEmail
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(navController = navController)
        }

        // FIXED: Changed parameter name from applicantId to userId
        composable(Screen.AppliedJobs.route) {
            AppliedJobsScreen(
                userId = currentUser?.uid ?: "", // FIXED: Changed from applicantId to userId
                navController = navController
            )
        }

        composable(Screen.PostJob.route) {
            PostJobScreen(
                navController = navController,
                companyId = currentUser?.uid ?: "",
                companyName = currentUser?.displayName ?: "My Company",
                onJobPosted = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.EmployerJobs.route) {
            EmployerJobsScreen(
                companyId = currentUser?.uid ?: "",
                navController = navController
            )
        }

        composable(
            route = "${Screen.Applications.route}/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ApplicationsScreen(
                jobId = jobId,
                navController = navController
            )
        }

        composable(Screen.SavedJobs.route) {
            SavedJobsScreen(
                navController = navController,
                userId = currentUser?.uid ?: ""
            )
        }
    }
}