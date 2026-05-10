package com.example.a21068_fathul_mrnelson_project1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a21068_fathul_mrnelson_project1.ui.components.CustomBottomBar
import com.example.a21068_fathul_mrnelson_project1.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyJobsScreen(navController: NavController, viewModel: UserViewModel) {
    val appliedJobs = viewModel.userProfile.appliedJobs

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Applications", fontWeight = FontWeight.Bold) })
        },
        bottomBar = { CustomBottomBar(navController) }
    ) { padding ->
        if (appliedJobs.isEmpty()) {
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
                                Text("Status: ${job.status}", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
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
