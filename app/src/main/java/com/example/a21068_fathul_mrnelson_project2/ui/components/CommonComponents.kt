package com.example.a21068_fathul_mrnelson_project2.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.a21068_fathul_mrnelson_project2.model.JobEntry
import com.example.a21068_fathul_mrnelson_project2.navigation.Routes

/**
 * JobCard: A reusable UI component that displays job details.
 * Features:
 * - Expandable view to see job description.
 * - Guest restriction: Shows an alert if a guest tries to apply.
 * - Application state: Changes button text to "Applied" once clicked.
 */
@Composable
fun JobCard(
    job: JobEntry,
    isGuest: Boolean,
    isApplied: Boolean = false,
    onApply: () -> Unit,
    onRegisterClick: () -> Unit = {}
) {
    // Local state for UI interactions
    var expanded by remember { mutableStateOf(false) }
    var showGuestDialog by remember { mutableStateOf(false) }

    // Alert Dialog shown when a Guest tries to apply
    if (showGuestDialog) {
        AlertDialog(
            onDismissRequest = { showGuestDialog = false },
            title = { Text("Registration Required") },
            text = { Text("You must register to apply for jobs and track your applications.") },
            confirmButton = {
                Button(onClick = {
                    showGuestDialog = false
                    onRegisterClick()
                }) {
                    Text("Register Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGuestDialog = false }) {
                    Text("Maybe Later")
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(), // Smooth animation when expanding/collapsing
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { expanded = !expanded } // Toggle expansion on click
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Job Title and Pay
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = job.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = job.companyName,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(text = job.location, color = MaterialTheme.colorScheme.outline, fontSize = 12.sp)
                }
                // Price Badge
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = job.pay, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }

            // Expanded Section: Details and Apply Button
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                
                // Enhanced description handling
                Text(
                    text = job.description,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (job.description.isEmpty()) {
                    Text(
                        text = "No description available for this position.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { 
                        if (isGuest) {
                            showGuestDialog = true // Block guest application
                        } else {
                            onApply()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isApplied, // Disable if already applied
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isApplied) "Applied" else "Apply Now")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Category Tag (e.g., Retail, F&B)
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = job.tag, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

/**
 * CustomBottomBar: The navigation bar displayed at the bottom of main screens.
 * Highlights the active route and handles navigation between Home, My Jobs, Messages, and Profile.
 */
@Composable
fun CustomBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 20.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            // List of navigation destinations
            val navItems = listOf(
                Triple("Discover", Icons.Default.Search, Routes.HOME),
                Triple("Community", Icons.Default.Groups, Routes.COMMUNITY_BOARD),
                Triple("My Jobs", Icons.Outlined.WorkOutline, Routes.MY_JOBS),
                Triple("Message", Icons.Outlined.ChatBubbleOutline, Routes.MESSAGES),
                Triple("Profile", Icons.Outlined.PersonOutline, Routes.PROFILE_SUMMARY)
            )

            navItems.forEach { (label, icon, route) ->
                val isSelected = currentRoute == route
                NavigationBarItem(
                    selected = isSelected,
                    alwaysShowLabel = true,
                    onClick = {
                        // Standard navigation pattern for bottom bars to avoid multiple copies of screens
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { 
                        Icon(
                            imageVector = icon, 
                            contentDescription = label,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ) 
                    },
                    label = { 
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                )
            }
        }
    }
}

/**
 * ProfileInfoRow: A simple helper row used in the profile screen to show labels and values.
 */
@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.outline)
        Text(value, fontWeight = FontWeight.Medium)
    }
}


