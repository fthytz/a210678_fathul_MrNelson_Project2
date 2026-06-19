package com.example.a21068_fathul_mrnelson_project2.data

import com.example.a21068_fathul_mrnelson_project2.data.local.UserDao
import com.example.a21068_fathul_mrnelson_project2.model.UserProfile
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    val userProfile: Flow<UserProfile?> = userDao.getUserProfile()

    suspend fun saveUserProfile(profile: UserProfile) {
        userDao.insertUserProfile(profile)
    }

    suspend fun findUser(identifier: String): UserProfile? {
        return userDao.findUser(identifier)
    }

    suspend fun logoutAll() {
        userDao.logoutAll()
    }

    suspend fun clearProfile() {
        userDao.clearProfile()
    }
}
