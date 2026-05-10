package com.example.a21068_fathul_mrnelson_project1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a21068_fathul_mrnelson_project1.navigation.Routes
import com.example.a21068_fathul_mrnelson_project1.ui.components.CustomBottomBar
import com.example.a21068_fathul_mrnelson_project1.ui.components.JobCard
import com.example.a21068_fathul_mrnelson_project1.viewmodel.UserViewModel

/**
 * HomeScreen: The main landing page of the app.
 * It displays a greeting, a registration banner (for guests), 
 * and a personalized list of jobs.
 */
@Composable
fun HomeScreen(navController: NavController, viewModel: UserViewModel) {
    // Collect the current user profile from the ViewModel
    val user = viewModel.userProfile

    Scaffold(
        // Bottom navigation bar for app-wide movement
        bottomBar = { CustomBottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()) // Enable scrolling for long content
        ) {
            // --- TOP BAR SECTION ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LokerMaju",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                // Profile Avatar/Initials Circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = if (user.name.length >= 2) user.name.take(2).uppercase() 
                                   else if (user.name.isNotEmpty()) user.name.take(1).uppercase() 
                                   else "GU"
                    Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // --- PROMO BANNER (ONLY FOR GUESTS) ---
            if (user.name == "Guest") {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            "Jana Pendapatan",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Find flexible work today and secure your future.",
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Navigate to registration when clicked
                        Button(
                            onClick = { navController.navigate(Routes.REGISTER) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "Daftar Sekarang",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // --- JOB LIST HEADER ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (user.name == "Guest") "🔥 Hot Picks" else "🎯 For You",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                // "See All" button navigates to the categorized job list
                TextButton(onClick = { navController.navigate(Routes.ALL_JOBS) }) {
                    Text("See All", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- FILTERED JOB LIST ---
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Determine which jobs to show:
                // Guests see "Hot Picks" (first 5), registered users see jobs matching their preferences.
                val displayJobs = if (user.name == "Guest") {
                    viewModel.availableJobs.take(5)
                } else {
                    viewModel.availableJobs.filter { job ->
                        user.jobPreferences.contains(job.tag)
                    }.ifEmpty { viewModel.availableJobs.take(3) }
                }

                displayJobs.forEach { job ->
                    JobCard(
                        job = job,
                        isGuest = user.name == "Guest",
                        onApply = { viewModel.applyForJob(job) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
