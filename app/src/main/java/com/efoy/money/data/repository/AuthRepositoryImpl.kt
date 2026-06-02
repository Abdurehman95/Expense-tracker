package com.efoy.money.data.repository

import com.efoy.money.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

import android.content.Context

class AuthRepositoryImpl @Inject constructor(
    private val context: Context,
    private val firebaseAuth: FirebaseAuth,
    private val storage: FirebaseStorage
) : AuthRepository {

    private val prefs = context.getSharedPreferences("efoy_profile_prefs", Context.MODE_PRIVATE)

    private fun saveUriToInternalStorage(uri: android.net.Uri, uid: String): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val file = java.io.File(context.filesDir, "profile_$uid.jpg")
            val outputStream = java.io.FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun isUserLoggedInFlow(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser != null)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    override fun getProfileImageUrl(): String? {
        val uid = firebaseAuth.currentUser?.uid ?: return null
        val firebasePhotoUrl = firebaseAuth.currentUser?.photoUrl?.toString()
        if (!firebasePhotoUrl.isNullOrEmpty() && firebasePhotoUrl.startsWith("http")) {
            return firebasePhotoUrl
        }
        val localPath = prefs.getString("profile_image_$uid", null)
        if (localPath != null) {
            val file = java.io.File(localPath)
            if (file.exists()) {
                return android.net.Uri.fromFile(file).toString()
            }
        }
        return firebasePhotoUrl
    }

    override suspend fun updateProfileImage(uri: android.net.Uri): Result<String> {
        return try {
            val uid = firebaseAuth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
            val localPath = saveUriToInternalStorage(uri, uid)
            if (localPath != null) {
                prefs.edit().putString("profile_image_$uid", localPath).apply()
            }
            var urlString = localPath?.let { android.net.Uri.fromFile(java.io.File(it)).toString() } ?: uri.toString()
            try {
                val ref = storage.reference.child("profile_images/$uid.jpg")
                ref.putFile(uri).await()
                urlString = ref.downloadUrl.await().toString()
            } catch (storageException: Exception) {
                storageException.printStackTrace()
            }
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setPhotoUri(android.net.Uri.parse(urlString))
                .build()
            firebaseAuth.currentUser?.updateProfile(profileUpdates)?.await()
            Result.success(urlString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            if (result.user?.isEmailVerified == false) {
                firebaseAuth.signOut()
                return Result.failure(Exception("Please verify your email address before logging in. Check your inbox."))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<Unit> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            result.user?.updateProfile(profileUpdates)?.await()
            // Send email verification automatically after registration
            result.user?.sendEmailVerification()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    override fun getUserName(): String? {
        return firebaseAuth.currentUser?.displayName
    }

    override fun getUserEmail(): String? {
        return firebaseAuth.currentUser?.email
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        return try {
            firebaseAuth.currentUser?.sendEmailVerification()?.await()
                ?: return Result.failure(Exception("No user logged in"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isEmailVerified(): Boolean {
        return firebaseAuth.currentUser?.isEmailVerified ?: false
    }

    override fun logout() {
        firebaseAuth.signOut()
    }
}
