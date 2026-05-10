package com.example.a21068_fathul_mrnelson_project1.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.a21068_fathul_mrnelson_project1.model.AppliedJob
import com.example.a21068_fathul_mrnelson_project1.model.JobEntry
import com.example.a21068_fathul_mrnelson_project1.model.UserProfile

/**
 * UserViewModel: The central state management class for the application.
 * It holds the user's profile data and the list of available jobs,
 * ensuring that data persists across screen rotations and navigation.
 */
class UserViewModel : ViewModel() {
    
    // userProfile: Holds the current user's data. 
    // It's a mutableState so that the UI automatically updates when this changes.
    var userProfile by mutableStateOf(UserProfile())
        private set

    // availableJobs: A mock database of job postings available in the app.
    // Categorized by tags: Retail, F&B, Logistics, Delivery, Office, Software.
    val availableJobs = listOf(
        // Retail Category
        JobEntry(1, "Retail Assistant - Mitsui", "Sepang, Selangor", "RM 88/shift", "Retail", "Involves stocking shelves and assisting customers."),
        JobEntry(4, "Sales Associate - H&M", "Pavilion KL", "RM 120/shift", "Retail", "Assist customers with finding clothes and managing fitting rooms."),
        JobEntry(5, "Cashier - Lotus's", "Cheras", "RM 95/shift", "Retail", "Handle transactions and provide excellent service at checkout."),
        JobEntry(6, "Promoter - Harvey Norman", "Mid Valley", "RM 150/day", "Retail", "Promote electronic goods and answer customer inquiries."),
        JobEntry(7, "Store Packer - Uniqlo", "One Utama", "RM 90/shift", "Retail", "Organize inventory and maintain store tidiness."),

        // F&B Category
        JobEntry(2, "Tea Barista - ZUS Coffee", "Petaling Jaya", "RM 130/shift", "F&B", "Responsible for preparing high-quality beverages."),
        JobEntry(8, "Kitchen Helper - Sushi King", "Setia City Mall", "RM 110/shift", "F&B", "Assist chefs with food preparation and kitchen cleaning."),
        JobEntry(9, "Waiter/Waitress - Nando's", "Sunway Pyramid", "RM 100/shift", "F&B", "Take orders and serve food to customers with a smile."),
        JobEntry(10, "Bartender - Rooftop Bar", "KLCC Area", "RM 200/shift", "F&B", "Craft cocktails and manage the bar area efficiently."),
        JobEntry(11, "Pastry Assistant - Lavender", "Damansara", "RM 120/shift", "F&B", "Help with baking and decorating fresh pastries."),

        // Logistics Category
        JobEntry(3, "Warehouse Packer", "Shah Alam", "RM 100/shift", "Logistics", "Packing orders accurately and ensuring timely dispatch."),
        JobEntry(12, "Inventory Taker", "Klang", "RM 110/shift", "Logistics", "Perform stock counts and update inventory records."),
        JobEntry(13, "Forklift Operator", "Bukit Raja", "RM 180/day", "Logistics", "Operate forklifts to move heavy goods safely."),
        JobEntry(14, "Sorting Clerk - NinjaVan", "Subang Jaya", "RM 95/shift", "Logistics", "Sort parcels based on delivery zones."),
        JobEntry(15, "Loading Crew", "Port Klang", "RM 120/shift", "Logistics", "Load and unload shipping containers."),

        // Delivery Category
        JobEntry(16, "Bike Rider - GrabFood", "Kuala Lumpur", "RM 150/day", "Delivery", "Deliver food orders to customers quickly and safely."),
        JobEntry(17, "Van Driver - Shopee", "Petaling Jaya", "RM 200/day", "Delivery", "Deliver parcels to residential and commercial areas."),
        JobEntry(18, "Lorry Driver (3-Ton)", "Batu Caves", "RM 250/day", "Delivery", "Transport bulk goods across the Klang Valley."),
        JobEntry(19, "Document Runner", "Putrajaya", "RM 80/day", "Delivery", "Deliver important legal and government documents."),
        JobEntry(20, "Walker Delivery - Foodpanda", "Bukit Bintang", "RM 60/day", "Delivery", "Deliver short-distance orders on foot."),

        // Office Category
        JobEntry(21, "Data Entry Clerk", "Mont Kiara", "RM 100/day", "Office", "Input data into company databases with high accuracy."),
        JobEntry(22, "Admin Assistant", "Bangsar South", "RM 120/day", "Office", "Handle phone calls, scheduling, and basic filing."),
        JobEntry(23, "Receptionist - Hotel", "Bukit Bintang", "RM 130/day", "Office", "Greet guests and manage check-ins/check-outs."),
        JobEntry(24, "Telemarketer", "Cyberjaya", "RM 150/day", "Office", "Make outbound calls to potential clients for lead generation."),
        JobEntry(25, "HR Support", "KL Sentral", "RM 140/day", "Office", "Assist with recruitment and employee record management."),

        // Software Category
        JobEntry(26, "Junior Developer - Startup", "Cyberjaya", "RM 250/day", "Software", "Assist with building web and mobile applications."),
        JobEntry(27, "QA Tester", "Bangsar", "RM 180/day", "Software", "Test software for bugs and report issues to the team."),
        JobEntry(28, "UI/UX Designer Trainee", "PJ State", "RM 150/day", "Software", "Help create user-friendly designs and prototypes."),
        JobEntry(29, "IT Support Tech", "Shah Alam", "RM 160/day", "Software", "Troubleshoot hardware and software issues for employees."),
        JobEntry(30, "Technical Writer", "Remote", "RM 200/day", "Software", "Document APIs and create user manuals for software products.")
    )

    /**
     * Updates the user's profile information.
     * @param name New name.
     * @param preferences List of selected job categories.
     * @param location New preferred location.
     */
    fun updateProfile(name: String, preferences: List<String>, location: String) {
        userProfile = userProfile.copy(name = name, jobPreferences = preferences, location = location)
    }

    /**
     * Adds a job to the user's applied list.
     * Prevents duplicate applications for the same job title.
     */
    fun applyForJob(job: JobEntry) {
        if (userProfile.appliedJobs.none { it.title == job.title }) {
            val newApplied = userProfile.appliedJobs + AppliedJob(job.title, "Applied")
            userProfile = userProfile.copy(appliedJobs = newApplied)
        }
    }

    /**
     * Updates the resume filename in the profile.
     */
    fun uploadResume(fileName: String) {
        userProfile = userProfile.copy(resumeName = fileName)
    }

    /**
     * Updates the profile photo URI in the profile.
     */
    fun updateProfilePhoto(uri: String) {
        userProfile = userProfile.copy(profilePhotoUri = uri)
    }
}
