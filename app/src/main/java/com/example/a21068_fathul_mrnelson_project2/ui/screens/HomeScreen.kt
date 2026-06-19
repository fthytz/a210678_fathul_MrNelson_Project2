package com.example.a21068_fathul_mrnelson_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a21068_fathul_mrnelson_project2.navigation.Routes
import com.example.a21068_fathul_mrnelson_project2.ui.components.CustomBottomBar
import com.example.a21068_fathul_mrnelson_project2.ui.components.JobCard
import com.example.a21068_fathul_mrnelson_project2.utils.LocationHelper
import com.example.a21068_fathul_mrnelson_project2.viewmodel.UserViewModel
import kotlinx.coroutines.launch

/**
 * HomeScreen: The main landing page of the app.
 * It displays a greeting, a registration banner (for guests), 
 * and a personalized list of jobs.
 */
@Composable
fun HomeScreen(navController: NavController, viewModel: UserViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by viewModel.userProfile.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            scope.launch {
                val helper = LocationHelper(context)
                val location = helper.getCurrentLocation()
                location?.let { viewModel.updateUserLocation(it) }
            }
        }
    }

    // Trigger location update once on start if not already available
    LaunchedEffect(Unit) {
        if (userLocation == null) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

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
            if (!user.isLoggedIn) {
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
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Navigate to registration
                            Button(
                                onClick = { navController.navigate(Routes.REGISTER) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Daftar", fontWeight = FontWeight.Bold)
                            }

                            // Navigate to login
                            OutlinedButton(
                                onClick = { navController.navigate(Routes.LOGIN) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                            ) {
                                Text("Log Masuk", fontWeight = FontWeight.Bold)
                            }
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
                    text = if (!user.isLoggedIn) "🔥 Hot Picks" else "🎯 For You",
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
            val displayJobs by viewModel.homeDisplayJobs.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()

            if (isLoading && displayJobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    displayJobs.forEach { job ->
                        key(job.id) {
                            JobCard(
                                job = job,
                                isGuest = !user.isLoggedIn,
                                isApplied = user.appliedJobs.any { it.title == job.title },
                                onApply = { viewModel.applyForJob(job) },
                                onRegisterClick = { navController.navigate(Routes.REGISTER) }
                            )
                        }
                    }

                    // Community Referral Banner
                    Card(
                        onClick = { navController.navigate(Routes.COMMUNITY_BOARD) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Community Referrals", fontWeight = FontWeight.Bold)
                                Text("Find jobs shared by the community", fontSize = 12.sp)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

