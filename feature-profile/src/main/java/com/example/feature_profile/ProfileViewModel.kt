package com.example.feature_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.core.ProfilePreferences
import com.example.core.core.UserProfile
import com.example.core.core.profileDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profilePreferences: ProfilePreferences
) : ViewModel() {

    val profile: StateFlow<UserProfile> = profilePreferences.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), UserProfile())

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            profilePreferences.saveProfile(profile)
        }
    }
}