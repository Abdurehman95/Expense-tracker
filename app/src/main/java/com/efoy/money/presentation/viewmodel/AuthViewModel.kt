package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val userName: String? = null,
    val userEmail: String? = null,
    val profileImageUrl: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val isUserLoggedIn: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        AuthState(
            isUserLoggedIn = repository.isUserLoggedIn(),
            userName = repository.getUserName(),
            userEmail = repository.getUserEmail(),
            profileImageUrl = repository.getProfileImageUrl()
        )
    )
    val state = _state.asStateFlow()

    init {
        refreshUser()
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            repository.isUserLoggedInFlow().collect { loggedIn ->
                _state.update { it.copy(isUserLoggedIn = loggedIn) }
                if (loggedIn) {
                    refreshUser()
                }
            }
        }
    }

    fun refreshUser() {
        _state.update { 
            it.copy(
                userName = repository.getUserName(),
                userEmail = repository.getUserEmail(),
                profileImageUrl = repository.getProfileImageUrl(),
                isUserLoggedIn = repository.isUserLoggedIn()
            )
        }
    }

    fun updateProfileImage(uri: android.net.Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val result = repository.updateProfileImage(uri)
            if (result.isSuccess) {
                _state.update { it.copy(isLoading = false, profileImageUrl = result.getOrNull()) }
            } else {
                _state.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repository.login(email, password)
            if (result.isSuccess) {
                _state.update { it.copy(isLoading = false, isSuccess = true, isUserLoggedIn = true) }
                onSuccess()
            } else {
                _state.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repository.register(name, email, password)
            if (result.isSuccess) {
                _state.update { it.copy(isLoading = false, isSuccess = true, isUserLoggedIn = true) }
                onSuccess()
            } else {
                _state.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = repository.signInWithGoogle(idToken)
            if (result.isSuccess) {
                _state.update { it.copy(isLoading = false, isSuccess = true, isUserLoggedIn = true) }
                onSuccess()
            } else {
                _state.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun logout() {
        repository.logout()
        _state.update { it.copy(isUserLoggedIn = false, userName = null, userEmail = null, profileImageUrl = null) }
    }
}
