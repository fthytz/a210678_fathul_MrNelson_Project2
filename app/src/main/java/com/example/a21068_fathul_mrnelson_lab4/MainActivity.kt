package com.example.a21068_fathul_mrnelson_lab4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a21068_fathul_mrnelson_lab4.ui.theme.A21068_fathul_MrNelson_lab4Theme

// --- Task 2: Data Class ---
data class UserProfile(
    val name: String = "Nelson",
    val jobPreference: String = "Software Engineer",
    val location: String = "Kuala Lumpur",
    val resumeName: String? = null,
    val appliedJobs: List<AppliedJob> = emptyList()
)

data class AppliedJob(
    val title: String,
    val status: String // "Applied" or "Approved"
)

data class JobEntry(
    val id: Int,
    val title: String,
    val location: String,
    val pay: String,
    val tag: String,
    val description: String
)

// --- Task 2: ViewModel Integration ---
class UserViewModel : ViewModel() {
    var userProfile by mutableStateOf(UserProfile())
        private set

    // Mock data for available jobs
    val availableJobs = listOf(
        JobEntry(1, "Retail Assistant - Mitsui", "Sepang, Selangor", "RM 88/shift", "Retail", "Involves stocking shelves and assisting customers."),
        JobEntry(2, "Tea Barista - PJ", "Petaling Jaya", "RM 130/shift", "F&B", "Responsible for preparing high-quality beverages."),
        JobEntry(3, "Warehouse Packer", "Shah Alam", "RM 100/shift", "Logistics", "Packing orders accurately and ensuring timely dispatch.")
    )

    fun updateProfile(name: String, job: String, location: String) {
        userProfile = userProfile.copy(name = name, jobPreference = job, location = location)
    }

    fun applyForJob(job: JobEntry) {
        if (userProfile.appliedJobs.none { it.title == job.title }) {
            val newApplied = userProfile.appliedJobs + AppliedJob(job.title, "Applied")
            userProfile = userProfile.copy(appliedJobs = newApplied)
        }
    }

    fun uploadResume(fileName: String) {
        userProfile = userProfile.copy(resumeName = fileName)
    }
}

// --- Task 1: Navigation Routes ---
object Routes {
    const val HOME = "home"
    const val PROFILE_SUMMARY = "profile_summary"
    const val PROFILE_FORM = "profile_form"
    const val MESSAGES = "messages"
    const val MY_JOBS = "my_jobs"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A21068_fathul_MrNelson_lab4Theme(dynamicColor = false) {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val userViewModel: UserViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(navController, userViewModel)
        }
        composable(Routes.PROFILE_SUMMARY) {
            ProfileSummaryScreen(navController, userViewModel)
        }
        composable(Routes.PROFILE_FORM) {
            ProfileFormScreen(navController, userViewModel)
        }
        composable(Routes.MESSAGES) {
            MessagesScreen(navController)
        }
        composable(Routes.MY_JOBS) {
            MyJobsScreen(navController, userViewModel)
        }
    }
}

// --- Task 1: Screen 1 - Home Screen ---
@Composable
fun HomeScreen(navController: NavController, viewModel: UserViewModel) {
    val user = viewModel.userProfile

    Scaffold(
        bottomBar = { CustomBottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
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
                IconButton(onClick = { navController.navigate(Routes.PROFILE_FORM) }) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = if (user.name.length >= 2) user.name.take(2).uppercase() else if (user.name.isNotEmpty()) user.name.take(1).uppercase() else "GU"
                        Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Welcome Card (ViewModel Data Display)
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Welcome back, ${user.name}!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Preference: ${user.jobPreference}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Location: ${user.location}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { navController.navigate(Routes.PROFILE_FORM) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Update My Profile")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Promo Banner
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                Column {
                    Text("Jana Pendapatan", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Find flexible work today and secure your future.", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Daftar Sekarang", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("👀 For You", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("See All", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                viewModel.availableJobs.forEach { job ->
                    JobCard(job, onApply = { viewModel.applyForJob(job) })
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// --- Task 1: Screen 2 - Profile Form Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileFormScreen(navController: NavController, viewModel: UserViewModel) {
    var name by remember { mutableStateOf(viewModel.userProfile.name) }
    var job by remember { mutableStateOf(viewModel.userProfile.jobPreference) }
    var loc by remember { mutableStateOf(viewModel.userProfile.location) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Update Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Enter your details to personalize your experience.", style = MaterialTheme.typography.bodyMedium)
            
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = job,
                onValueChange = { job = it },
                label = { Text("Job Preference") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = loc,
                onValueChange = { loc = it },
                label = { Text("Preferred Location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    viewModel.updateProfile(name, job, loc)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- Task 1: Screen 3 - Messages Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Messages", fontWeight = FontWeight.Bold) }
            )
        },
        bottomBar = { CustomBottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(16.dp))
            Text("No messages yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.outline)
        }
    }
}

// --- Screen 4: My Jobs Screen ---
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

// --- Screen 5: Profile Summary Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSummaryScreen(navController: NavController, viewModel: UserViewModel) {
    val user = viewModel.userProfile

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = { navController.navigate(Routes.PROFILE_FORM) }) {
                        Text("Edit")
                    }
                }
            )
        },
        bottomBar = { CustomBottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Image Placeholder
            Box(
                modifier = Modifier.size(100.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(user.name.take(1).uppercase(), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text(user.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(user.location, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(32.dp))

            // Info Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileInfoRow("Preference", user.jobPreference)
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    ProfileInfoRow("Applied Jobs", user.appliedJobs.size.toString())
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Resume Section
            Text("Resume", modifier = Modifier.align(Alignment.Start), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { viewModel.uploadResume("resume_nelson_2024.pdf") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(user.resumeName ?: "Upload PDF Resume")
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.outline)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

// --- Reusable Components (Expandable Job Card Restored) ---
@Composable
fun JobCard(job: JobEntry, onApply: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var isApplied by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = job.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = job.location, color = MaterialTheme.colorScheme.outline, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = job.pay, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = job.description + " Requirement: 1 year experience in ${job.tag}. Flexible working hours.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { 
                        onApply()
                        isApplied = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isApplied,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isApplied) "Applied" else "Apply Now")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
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
            val navItems = listOf(
                Triple("Discover", Icons.Default.Search, Routes.HOME),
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

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    A21068_fathul_MrNelson_lab4Theme(dynamicColor = false) {
        AppNavigation()
    }
}
