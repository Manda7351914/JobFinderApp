package com.abc.careerpulse.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abc.careerpulse.presentation.navigation.Screen
import com.abc.careerpulse.presentation.screens.common.ProfileScreen
import com.abc.careerpulse.presentation.screens.common.SavedJobsScreen
import com.abc.careerpulse.presentation.screens.employer.ApplicationsScreen
import com.abc.careerpulse.presentation.screens.employer.EmployerJobsScreen
import com.abc.careerpulse.presentation.screens.employer.PostJobScreen
import com.abc.careerpulse.presentation.screens.jobseeker.AppliedJobsScreen
import com.abc.careerpulse.presentation.screens.jobseeker.SearchScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    userId: String,
    navController: NavController
) {
    val mainNavController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                DrawerHeader()

                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = currentDestination?.route == Screen.Profile.route,
                    onClick = {
                        mainNavController.navigate(Screen.Profile.route) {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") }
                )

                NavigationDrawerItem(
                    label = { Text("Saved Jobs") },
                    selected = currentDestination?.route == Screen.SavedJobs.route,
                    onClick = {
                        mainNavController.navigate(Screen.SavedJobs.route) {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Saved Jobs") }
                )

                NavigationDrawerItem(
                    label = { Text("Applied Jobs") },
                    selected = currentDestination?.route == Screen.AppliedJobs.route,
                    onClick = {
                        mainNavController.navigate(Screen.AppliedJobs.route) {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.History, contentDescription = "Applied Jobs") }
                )

                NavigationDrawerItem(
                    label = { Text("Employer Jobs") },
                    selected = currentDestination?.route == Screen.EmployerJobs.route,
                    onClick = {
                        mainNavController.navigate(Screen.EmployerJobs.route) {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Business, contentDescription = "Employer Jobs") }
                )

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    icon = { Icon(Icons.Default.Logout, contentDescription = "Logout") }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            when (currentDestination?.route) {
                                Screen.Search.route -> "Search Jobs"
                                Screen.SavedJobs.route -> "Saved Jobs"
                                Screen.AppliedJobs.route -> "Applied Jobs"
                                Screen.EmployerJobs.route -> "My Jobs"
                                Screen.Profile.route -> "Profile"
                                else -> "CareerPulse"
                            }
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        if (currentDestination?.route == Screen.Search.route) {
                            IconButton(
                                onClick = { /* Handle notifications */ }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val items = listOf(
                        Screen.Search to Icons.Default.Search,
                        Screen.SavedJobs to Icons.Default.Bookmark,
                        Screen.Profile to Icons.Default.Person
                    )

                    items.forEach { (screen, icon) ->
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = screen.route) },
                            label = { Text(screen.route.replace("_", " ").replaceFirstChar { it.uppercase() }) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                mainNavController.navigate(screen.route) {
                                    popUpTo(mainNavController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = mainNavController,
                startDestination = Screen.Search.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Search.route) {
                    SearchScreen(navController = mainNavController)
                }

                composable(Screen.SavedJobs.route) {
                    SavedJobsScreen(userId = userId, navController = mainNavController)
                }

                // FIXED: Changed parameter name from applicantId to userId
                composable(Screen.AppliedJobs.route) {
                    AppliedJobsScreen(userId = userId, navController = mainNavController)
                }

                composable(Screen.EmployerJobs.route) {
                    EmployerJobsScreen(companyId = userId, navController = mainNavController)
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(navController = mainNavController)
                }

                composable(Screen.PostJob.route) {
                    PostJobScreen(
                        companyId = userId,
                        companyName = "Your Company",
                        navController = mainNavController,
                        onJobPosted = {
                            mainNavController.popBackStack()
                        }
                    )
                }

                composable(
                    "${Screen.Applications.route}/{jobId}",
                    arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                    ApplicationsScreen(jobId = jobId, navController = mainNavController)
                }
            }
        }
    }
}

@Composable
fun DrawerHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Text(
            text = "CareerPulse",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Find your dream job",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}