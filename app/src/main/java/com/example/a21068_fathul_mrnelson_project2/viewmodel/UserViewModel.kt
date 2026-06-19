package com.example.a21068_fathul_mrnelson_project2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a21068_fathul_mrnelson_project2.data.JobRepository
import com.example.a21068_fathul_mrnelson_project2.data.UserRepository
import com.example.a21068_fathul_mrnelson_project2.model.AppliedJob
import com.example.a21068_fathul_mrnelson_project2.model.CommunityJob
import com.example.a21068_fathul_mrnelson_project2.model.JobEntry
import com.example.a21068_fathul_mrnelson_project2.model.UserProfile
import com.example.a21068_fathul_mrnelson_project2.utils.UserLocation
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * UserViewModel: The central state management class for the application.
 * It holds the user's profile data and the list of available jobs,
 * ensuring that data persists across screen rotations and navigation.
 */
class UserViewModel(
    private val repository: UserRepository,
    private val jobRepository: JobRepository
) : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    
    // userProfile: Holds the current user's data from the database.
    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _liveJobs = MutableStateFlow<List<JobEntry>>(emptyList())
    val liveJobs: StateFlow<List<JobEntry>> = _liveJobs.asStateFlow()

    private val _userLocation = MutableStateFlow<UserLocation?>(null)
    val userLocation: StateFlow<UserLocation?> = _userLocation.asStateFlow()

    // Optimized filtered jobs to prefer live data when available
    val homeDisplayJobs: StateFlow<List<JobEntry>> = kotlinx.coroutines.flow.combine(userProfile, liveJobs) { user, live ->
        val sourceList = live.ifEmpty { availableJobs }
        
        if (!user.isLoggedIn) {
            sourceList.take(5)
        } else {
            sourceList.filter { job ->
                user.jobPreferences.contains(job.tag)
            }.ifEmpty { sourceList.take(3) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Community Jobs
    val communityJobs: StateFlow<List<CommunityJob>> = db.collection("community_jobs")
        .orderBy("timestamp", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
            snapshot.toObjects(CommunityJob::class.java)
        }
        .catch { e ->
            _error.value = "Firestore Error: ${e.message}"
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            // 1. Initial sync: If logged in, refresh local data from Firestore
            userProfile.value.let { profile ->
                if (profile.isLoggedIn && profile.username.isNotEmpty()) {
                    try {
                        val snapshot = db.collection("users").document(profile.username).get().await()
                        val remoteProfile = snapshot.toObject(UserProfile::class.java)
                        if (remoteProfile != null) {
                            repository.saveUserProfile(remoteProfile.copy(isLoggedIn = true))
                        }
                    } catch (e: Exception) {
                        // Silent fail for background sync
                    }
                }
            }

            // 2. Location-based job fetching
            combine(userLocation, userProfile) { loc, profile ->
                // Prefer GPS location if valid, fallback to profile location
                if (loc != null && loc.city != "Unknown Location" && loc.city != "Unknown") {
                    loc.city
                } else if (profile.location.isNotBlank()) {
                    profile.location
                } else {
                    null
                }
            }.distinctUntilChanged().collect { searchLocation ->
                // Only fetch if we have a valid location or if it's the first time
                fetchJobs(searchLocation)
            }
        }
    }

    fun postJobToCommunity(job: CommunityJob) {
        viewModelScope.launch {
            try {
                val docRef = db.collection("community_jobs").document()
                val jobWithId = job.copy(id = docRef.id, postedBy = userProfile.value.name)
                docRef.set(jobWithId).await()
            } catch (e: Exception) {
                _error.value = "Failed to post job: ${e.message}"
            }
        }
    }

    fun fetchJobs(location: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val jobs = jobRepository.fetchLiveJobs(location)
                if (jobs.isEmpty()) {
                    _error.value = "No jobs found for this location. Showing local backup."
                    _liveJobs.value = availableJobs
                } else {
                    _liveJobs.value = jobs
                }
            } catch (e: Exception) {
                _error.value = "An error occurred: ${e.message}"
                _liveJobs.value = availableJobs
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateUserLocation(location: UserLocation) {
        _userLocation.value = location
    }

    fun clearError() {
        _error.value = null
    }

    // availableJobs: A mock database of job postings available in the app.
    val availableJobs = listOf(
        // Retail Category
        JobEntry(1, "Retail Assistant", "Mitsui Outlet", "Sepang, Selangor", "RM 88/shift", "Retail", "Involves stocking shelves and assisting customers."),
        JobEntry(4, "Sales Associate", "H&M", "Pavilion KL", "RM 120/shift", "Retail", "Assist customers with finding clothes and managing fitting rooms."),
        JobEntry(5, "Cashier", "Lotus's", "Cheras", "RM 95/shift", "Retail", "Handle transactions and provide excellent service at checkout."),
        JobEntry(6, "Promoter", "Harvey Norman", "Mid Valley", "RM 150/day", "Retail", "Promote electronic goods and answer customer inquiries."),
        JobEntry(7, "Store Packer", "Uniqlo", "One Utama", "RM 90/shift", "Retail", "Organize inventory and maintain store tidiness."),

        // F&B Category
        JobEntry(2, "Tea Barista", "ZUS Coffee", "Petaling Jaya", "RM 130/shift", "F&B", "Responsible for preparing high-quality beverages."),
        JobEntry(8, "Kitchen Helper", "Sushi King", "Setia City Mall", "RM 110/shift", "F&B", "Assist chefs with food preparation and kitchen cleaning."),
        JobEntry(9, "Waiter/Waitress", "Nando's", "Sunway Pyramid", "RM 100/shift", "F&B", "Take orders and serve food to customers with a smile."),
        JobEntry(10, "Bartender", "Rooftop Bar", "KLCC Area", "RM 200/shift", "F&B", "Craft cocktails and manage the bar area efficiently."),
        JobEntry(11, "Pastry Assistant", "Lavender", "Damansara", "RM 120/shift", "F&B", "Help with baking and decorating fresh pastries."),

        // Logistics Category
        JobEntry(3, "Warehouse Packer", "DHL Logistics", "Shah Alam", "RM 100/shift", "Logistics", "Packing orders accurately and ensuring timely dispatch."),
        JobEntry(12, "Inventory Taker", "Shopee Xpress", "Klang", "RM 110/shift", "Logistics", "Perform stock counts and update inventory records."),
        JobEntry(13, "Forklift Operator", "Lazada Warehouse", "Bukit Raja", "RM 180/day", "Logistics", "Operate forklifts to move heavy goods safely."),
        JobEntry(14, "Sorting Clerk", "NinjaVan", "Subang Jaya", "RM 95/shift", "Logistics", "Sort parcels based on delivery zones."),
        JobEntry(15, "Loading Crew", "Westports", "Port Klang", "RM 120/shift", "Logistics", "Load and unload shipping containers."),

        // Delivery Category
        JobEntry(16, "Bike Rider", "GrabFood", "Kuala Lumpur", "RM 150/day", "Delivery", "Deliver food orders to customers quickly and safely."),
        JobEntry(17, "Van Driver", "Shopee", "Petaling Jaya", "RM 200/day", "Delivery", "Deliver parcels to residential and commercial areas."),
        JobEntry(18, "Lorry Driver (3-Ton)", "The Lorry", "Batu Caves", "RM 250/day", "Delivery", "Transport bulk goods across the Klang Valley."),
        JobEntry(19, "Document Runner", "Lalamove", "Putrajaya", "RM 80/day", "Delivery", "Deliver important legal and government documents."),
        JobEntry(20, "Walker Delivery", "Foodpanda", "Bukit Bintang", "RM 60/day", "Delivery", "Deliver short-distance orders on foot."),

        // Office Category
        JobEntry(21, "Data Entry Clerk", "AIA Insurance", "Mont Kiara", "RM 100/day", "Office", "Input data into company databases with high accuracy."),
        JobEntry(22, "Admin Assistant", "Maxis", "Bangsar South", "RM 120/day", "Office", "Handle phone calls, scheduling, and basic filing."),
        JobEntry(23, "Receptionist", "Hilton Hotel", "Bukit Bintang", "RM 130/day", "Office", "Greet guests and manage check-ins/check-outs."),
        JobEntry(24, "Telemarketer", "Telekom Malaysia", "Cyberjaya", "RM 150/day", "Office", "Make outbound calls to potential clients for lead generation."),
        JobEntry(25, "HR Support", "CIMB Bank", "KL Sentral", "RM 140/day", "Office", "Assist with recruitment and employee record management."),

        // Software Category
        JobEntry(26, "Junior Developer", "Grab Tech", "Cyberjaya", "RM 250/day", "Software", "Assist with building web and mobile applications."),
        JobEntry(27, "QA Tester", "Carsome", "Bangsar", "RM 180/day", "Software", "Test software for bugs and report issues to the team."),
        JobEntry(28, "UI/UX Designer Trainee", "Mindvalley", "PJ State", "RM 150/day", "Software", "Help create user-friendly designs and prototypes."),
        JobEntry(29, "IT Support Tech", "Intel", "Shah Alam", "RM 160/day", "Software", "Troubleshoot hardware and software issues for employees."),
        JobEntry(30, "Technical Writer", "Microsoft", "Remote", "RM 200/day", "Software", "Document APIs and create user manuals for software products.")
    )

    /**
     * Registers a new user and logs them in.
     */
    fun register(name: String, username: String, phone: String, password: String, preferences: List<String>) {
        viewModelScope.launch {
            repository.logoutAll() // Logout any current session
            val newUser = UserProfile(
                name = name,
                username = username,
                phoneNumber = phone,
                password = password,
                jobPreferences = preferences,
                isLoggedIn = true
            )
            repository.saveUserProfile(newUser)
            syncProfileToFirestore(newUser)
        }
    }

    /**
     * Attempts to log in a user. Returns true if successful.
     */
    fun login(identifier: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            var user = repository.findUser(identifier)

            // If not found locally, try to fetch from Firestore
            if (user == null) {
                try {
                    val snapshot = db.collection("users").document(identifier).get().await()
                    if (snapshot.exists()) {
                        user = snapshot.toObject(UserProfile::class.java)
                    }
                } catch (e: Exception) {
                    _error.value = "Cloud Login Error: ${e.message}"
                }
            }

            if (user != null && user.password == password) {
                repository.logoutAll()
                val loggedInUser = user.copy(isLoggedIn = true)
                repository.saveUserProfile(loggedInUser)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    /**
     * Updates the user's profile information.
     * @param name New name.
     * @param preferences List of selected job categories.
     * @param location New preferred location.
     */
    fun updateProfile(name: String, preferences: List<String>, location: String) {
        viewModelScope.launch {
            val currentProfile = userProfile.value
            if (currentProfile.isLoggedIn) {
                val updatedProfile = currentProfile.copy(name = name, jobPreferences = preferences, location = location)
                repository.saveUserProfile(updatedProfile)
                syncProfileToFirestore(updatedProfile)
            }
        }
    }

    /**
     * Adds a job to the user's applied list.
     * Prevents duplicate applications for the same job title.
     */
    fun applyForJob(job: JobEntry) {
        viewModelScope.launch {
            val currentProfile = userProfile.value
            if (currentProfile.isLoggedIn && currentProfile.appliedJobs.none { it.title == job.title }) {
                val newApplied = currentProfile.appliedJobs + AppliedJob(
                    title = job.title,
                    companyName = job.companyName,
                    status = "Applied"
                )
                val updatedProfile = currentProfile.copy(appliedJobs = newApplied)
                repository.saveUserProfile(updatedProfile)
                syncProfileToFirestore(updatedProfile)
            }
        }
    }

    /**
     * Updates the resume filename in the profile.
     */
    fun uploadResume(fileName: String) {
        viewModelScope.launch {
            val currentProfile = userProfile.value
            if (currentProfile.isLoggedIn) {
                val updatedProfile = currentProfile.copy(resumeName = fileName)
                repository.saveUserProfile(updatedProfile)
                syncProfileToFirestore(updatedProfile)
            }
        }
    }

    /**
     * Updates the profile photo URI in the profile.
     */
    fun updateProfilePhoto(uri: String) {
        viewModelScope.launch {
            val currentProfile = userProfile.value
            if (currentProfile.isLoggedIn) {
                val updatedProfile = currentProfile.copy(profilePhotoUri = uri)
                repository.saveUserProfile(updatedProfile)
                syncProfileToFirestore(updatedProfile)
            }
        }
    }

    /**
     * Internal helper to sync local profile changes to Firestore.
     */
    private fun syncProfileToFirestore(profile: UserProfile) {
        if (profile.username.isNotEmpty()) {
            viewModelScope.launch {
                try {
                    // Use username as the unique document ID in Firestore
                    db.collection("users").document(profile.username).set(profile).await()
                } catch (e: Exception) {
                    _error.value = "Failed to sync to cloud: ${e.message}"
                }
            }
        }
    }

    /**
     * Resets the user profile to default (logout).
     */
    fun logout() {
        viewModelScope.launch {
            repository.logoutAll()
        }
    }
}

