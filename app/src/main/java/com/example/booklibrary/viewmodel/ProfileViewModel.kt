package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.UserProfile
import com.example.booklibrary.repository.AuthRepository
import com.example.booklibrary.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class ProfileViewModel : ViewModel() {
    
    private val profileRepository = UserProfileRepository()
    private val authRepository = AuthRepository()
    
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    init {
        loadProfile()
    }
    
    fun loadProfile() {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUser()?.uid ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            profileRepository.getUserProfile(userId)
                .onSuccess { profile ->
                    if (profile != null) {
                        _uiState.value = _uiState.value.copy(
                            profile = profile,
                            isLoading = false,
                            errorMessage = null
                        )
                    } else {
                        // Create default profile from Firebase Auth user
                        val user = authRepository.getCurrentUser()
                        val defaultProfile = UserProfile(
                            userId = userId,
                            email = user?.email ?: "",
                            fullName = user?.displayName ?: "",
                            age = 0,
                            gender = "",
                            photoUrl = user?.photoUrl?.toString() ?: ""
                        )
                        _uiState.value = _uiState.value.copy(
                            profile = defaultProfile,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load profile"
                    )
                }
        }
    }
    
    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            
            val userId = authRepository.getCurrentUser()?.uid ?: return@launch
            val profileToSave = profile.copy(userId = userId)
            
            profileRepository.updateUserProfile(profileToSave)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        profile = profileToSave,
                        isSaving = false,
                        errorMessage = null
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = e.message ?: "Failed to save profile"
                    )
                }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

