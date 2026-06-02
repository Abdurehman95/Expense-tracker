package com.efoy.money.data.repository

import com.efoy.money.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class MockAuthRepositoryImpl @Inject constructor() : AuthRepository {
    private var mockProfileImageUrl: String? = null

    override fun isUserLoggedInFlow(): Flow<Boolean> {
        return flowOf(true)
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun register(name: String, email: String, password: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return Result.success(Unit)
    }

    override fun isUserLoggedIn(): Boolean {
        return true // Default to true for development convenience if using mock
    }

    override fun getUserName(): String? {
        return "Dawit Abraham"
    }

    override fun getUserEmail(): String? {
        return "dawit@example.com"
    }

    override fun getProfileImageUrl(): String? {
        return mockProfileImageUrl
    }

    override suspend fun updateProfileImage(uri: android.net.Uri): Result<String> {
        mockProfileImageUrl = uri.toString()
        return Result.success(uri.toString())
    }

    override fun logout() {
        mockProfileImageUrl = null
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        return Result.success(Unit)
    }

    override fun isEmailVerified(): Boolean {
        return true
    }
}
