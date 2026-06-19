package com.example.a21068_fathul_mrnelson_project2.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * UserProfile: Data class representing the user's personal information and app state.
 * Annotated as a Room Entity for local persistence.
 * 
 * @property id Primary key for the database, auto-generated.
 * @property name The display name, defaults to "Guest" for unregistered users.
 * @property username Unique username for login.
 * @property phoneNumber Phone number for login.
 * @property password Password for authentication.
 * @property isLoggedIn Flag to identify the currently active session.
 * @property jobPreferences A list of job categories the user is interested in.
 * @property location The user's preferred work location.
 * @property resumeName The name of the uploaded resume file (if any).
 * @property profilePhotoUri The URI string of the selected profile picture.
 * @property appliedJobs A history of jobs the user has applied for.
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String = "Guest",
    val username: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val isLoggedIn: Boolean = false,
    val jobPreferences: List<String> = emptyList(),
    val location: String = "Not Set",
    val resumeName: String? = null,
    val profilePhotoUri: String? = null,
    val appliedJobs: List<AppliedJob> = emptyList()
)

/**
 * AppliedJob: Represents a job application entry.
 * @property title The title of the job applied for.
 * @property status The current status (e.g., "Applied", "Approved").
 */
data class AppliedJob(
    val title: String = "",
    val companyName: String = "Unknown",
    val status: String = "" // "Applied" or "Approved"
)

/**
 * JobEntry: Represents a job posting available in the system.
 * @property id Unique identifier for the job.
 * @property title Name of the position.
 * @property location Where the job is located.
 * @property pay Payment details (e.g., "RM 100/shift").
 * @property tag Category of the job (e.g., "Retail", "F&B").
 * @property description A brief explanation of the job roles.
 */
data class JobEntry(
    val id: Int,
    val title: String,
    val companyName: String = "Unknown Company",
    val location: String,
    val pay: String,
    val tag: String,
    val description: String
)

