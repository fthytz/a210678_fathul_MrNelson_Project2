package com.example.a21068_fathul_mrnelson_project2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a21068_fathul_mrnelson_project2.navigation.Routes
import com.example.a21068_fathul_mrnelson_project2.ui.components.CustomBottomBar
import com.example.a21068_fathul_mrnelson_project2.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyJobsScreen(navController: NavController, viewModel: UserViewModel) {
    val user by viewModel.userProfile.collectAsState()
    val appliedJobs = user.appliedJobs

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Applications", fontWeight = FontWeight.Bold) })
        },
        bottomBar = { CustomBottomBar(navController) }
    ) { padding ->
        if (!user.isLoggedIn) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Log masuk untuk melihat permohonan anda.", color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { navController.navigate(Routes.LOGIN) }) {
                        Text("Log Masuk")
                    }
                }
            }
        } else if (appliedJobs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No jobs applied yet.", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            Column(
                modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                appliedJobs.forEach { job ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(job.title, fontWeight = FontWeight.Bold)
                                Text(job.companyName, color = MaterialTheme.colorScheme.outline, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Status: ${job.status}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (job.status == "Approved") {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50))
                            }
                        }
                    }
                }
            }
        }
    }
}

