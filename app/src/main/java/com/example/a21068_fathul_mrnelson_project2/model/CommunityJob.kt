package com.example.a21068_fathul_mrnelson_project2.model

import com.google.firebase.Timestamp

data class CommunityJob(
    val id: String = "",
    val title: String = "",
    val company: String = "",
    val description: String = "",
    val postedBy: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
