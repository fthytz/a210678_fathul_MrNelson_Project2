package com.example.a21068_fathul_mrnelson_project2.data

import com.example.a21068_fathul_mrnelson_project2.data.remote.JobApiService
import com.example.a21068_fathul_mrnelson_project2.model.JobEntry
import com.example.a21068_fathul_mrnelson_project2.model.toJobEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JobRepository(private val apiService: JobApiService) {
    suspend fun fetchLiveJobs(location: String? = null): List<JobEntry> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getJobs(page = 1, location = location)
            response.results.map { it.toJobEntry() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
