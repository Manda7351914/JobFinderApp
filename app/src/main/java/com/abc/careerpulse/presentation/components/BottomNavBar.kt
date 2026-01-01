package com.abc.careerpulse.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.abc.careerpulse.presentation.navigation.Screen

@Composable
fun BottomNavBar(
    navController: NavController,
    userType: String = "JOB_SEEKER" // or "EMPLOYER"
) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val jobSeekerItems = listOf(
        BottomNavItem(
            label = "Home",
            icon = Icons.Default.Home,
            route = Screen.Main.route
        ),
        BottomNavItem(
            label = "Search",
            icon = Icons.Default.Search,
            route = Screen.Search.route
        ),
        BottomNavItem(
            label = "Saved",
            icon = Icons.Default.Bookmark,
            route = Screen.SavedJobs.route
        ),
        BottomNavItem(
            label = "Profile",
            icon = Icons.Default.Person,
            route = Screen.Profile.route
        )
    )

    val employerItems = listOf(
        BottomNavItem(
            label = "Jobs",
            icon = Icons.Default.Work,
            route = Screen.EmployerJobs.route
        ),
        BottomNavItem(
            label = "Post Job",
            icon = Icons.Default.Home,
            route = Screen.PostJob.route
        ),
        BottomNavItem(
            label = "Profile",
            icon = Icons.Default.Person,
            route = Screen.Profile.route
        )
    )

    val items = if (userType == "EMPLOYER") employerItems else jobSeekerItems

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            // Pop up to the start destination of the graph to
                            // avoid building up a large stack of destinations
                            // on the back stack as users select items
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            // Avoid multiple copies of the same destination when
                            // reselecting the same item
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)