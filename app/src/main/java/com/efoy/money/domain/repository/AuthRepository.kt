package com.efoy.money.domain.repository

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun isUserLoggedInFlow(): Flow<Boolean>
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(name: String, email: String, password: String): Result<Unit>
    suspend fun signInWithGoogle(idToken: String): Result<Unit>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun sendEmailVerification(): Result<Unit>
    fun isEmailVerified(): Boolean
    fun isUserLoggedIn(): Boolean
    fun getUserName(): String?
    fun getUserEmail(): String?
    fun getProfileImageUrl(): String?
    suspend fun updateProfileImage(uri: android.net.Uri): Result<String>
    fun logout()
}
