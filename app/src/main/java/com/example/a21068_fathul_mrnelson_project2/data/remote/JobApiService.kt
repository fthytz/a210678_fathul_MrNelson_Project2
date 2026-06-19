package com.example.a21068_fathul_mrnelson_project2.data.remote

import com.example.a21068_fathul_mrnelson_project2.model.MuseResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface JobApiService {
    @GET("jobs")
    suspend fun getJobs(
        @Query("page") page: Int = 1,
        @Query("location") location: String? = null
    ): MuseResponse
}
