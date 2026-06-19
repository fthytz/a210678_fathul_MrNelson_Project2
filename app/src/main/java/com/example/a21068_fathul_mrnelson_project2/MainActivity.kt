package com.example.a21068_fathul_mrnelson_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a21068_fathul_mrnelson_project2.data.JobRepository
import com.example.a21068_fathul_mrnelson_project2.data.UserRepository
import com.example.a21068_fathul_mrnelson_project2.data.local.AppDatabase
import com.example.a21068_fathul_mrnelson_project2.data.remote.JobApiService
import com.example.a21068_fathul_mrnelson_project2.navigation.Routes
import com.example.a21068_fathul_mrnelson_project2.ui.screens.*
import com.example.a21068_fathul_mrnelson_project2.ui.theme.MrNelsonProject2Theme
import com.example.a21068_fathul_mrnelson_project2.viewmodel.UserViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Main Activity: The entry point of the Android application.
 * It sets up the UI using Jetpack Compose and initializes the navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Retrofit
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        val retrofit = Retrofit.Builder()
            .baseUrl("https://www.themuse.com/api/public/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
        
        val apiService = retrofit.create(JobApiService::class.java)
        val jobRepository = JobRepository(apiService)

        // Initialize database and repository
        val database = AppDatabase.getDatabase(this)
        val repository = UserRepository(database.userDao())
        
        // Factory to provide the repository to the ViewModel
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UserViewModel(repository, jobRepository) as T
            }
        }

        // Enable edge-to-edge display to allow content to draw behind system bars
        enableEdgeToEdge()
        
        setContent {
            // Apply the project's custom Material 3 theme
            MrNelsonProject2Theme(dynamicColor = false) {
                // Call the main navigation composable
                AppNavigation(viewModelFactory)
            }
        }
    }
}

/**
 * AppNavigation: Manages the screen transitions and data flow across the app.
 * Uses Jetpack Navigation Compose to define routes and handle user movement.
 */
@Composable
fun AppNavigation(factory: ViewModelProvider.Factory) {
    // NavController: Manages app navigation state and back stack
    val navController = rememberNavController()
    
    // UserViewModel: A shared state holder for user profile and job data
    // This is shared across all screens to keep data consistent
    val userViewModel: UserViewModel = viewModel(factory = factory)

    // NavHost: Defines the mapping between route names and Composable screens
    NavHost(navController = navController, startDestination = Routes.HOME) {
        
        // 1. Home Screen: The dashboard showing job picks and a registration banner
        composable(Routes.HOME) {
            HomeScreen(navController, userViewModel)
        }
        
        // 2. Profile Summary Screen: Displays user details, profile photo, and resume
        composable(Routes.PROFILE_SUMMARY) {
            ProfileSummaryScreen(navController, userViewModel)
        }
        
        // 3. Profile Form Screen: Allows users to edit their name, location, and job preferences
        composable(Routes.PROFILE_FORM) {
            ProfileFormScreen(navController, userViewModel)
        }
        
        // 4. Messages Screen: Contains conversation lists and detailed chat views
        composable(Routes.MESSAGES) {
            MessagesScreen(navController, userViewModel)
        }
        
        // 5. My Jobs Screen: Shows the list of jobs the user has applied for
        composable(Routes.MY_JOBS) {
            MyJobsScreen(navController, userViewModel)
        }
        
        // 6. Registration Screen: The initial form for Guests to join the platform
        composable(Routes.REGISTER) {
            RegistrationScreen(navController, userViewModel)
        }

        // 7. Login Screen: Authentication for existing users
        composable(Routes.LOGIN) {
            LoginScreen(navController, userViewModel)
        }
        
        // 8. All Jobs Screen: Lists every job categorized by their type (Retail, F&B, etc.)
        composable(Routes.ALL_JOBS) {
            AllJobsScreen(navController, userViewModel)
        }

        // 9. Community Board Screen: Real-time job referrals from Firestore
        composable(Routes.COMMUNITY_BOARD) {
            CommunityBoardScreen(userViewModel)
        }
    }
}
