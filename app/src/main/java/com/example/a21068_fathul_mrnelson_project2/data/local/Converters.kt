package com.example.a21068_fathul_mrnelson_project2.data.local

import androidx.room.TypeConverter
import com.example.a21068_fathul_mrnelson_project2.model.AppliedJob
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromAppliedJobList(value: List<AppliedJob>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAppliedJobList(value: String?): List<AppliedJob>? {
        val listType = object : TypeToken<List<AppliedJob>>() {}.type
        return gson.fromJson(value, listType)
    }
}
