package com.alltranslator.presentation.profile

import androidx.lifecycle.ViewModel
import com.alltranslator.data.PreferencesStore
import com.alltranslator.platform.ProfilePictureLauncher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserProfileViewModel(
    private val preferences: PreferencesStore,
) : ViewModel() {
    private val _profileImageBytes = MutableStateFlow(preferences.loadProfileImageBytes())
    val profileImageBytes: StateFlow<ByteArray?> = _profileImageBytes.asStateFlow()

    init {
        ProfilePictureLauncher.onImagePicked = { bytes ->
            preferences.saveProfileImageBytes(bytes)
            _profileImageBytes.value = bytes
        }
    }

    fun pickProfilePicture() {
        ProfilePictureLauncher.requestPick()
    }

    fun removeProfilePicture() {
        preferences.clearProfileImage()
        _profileImageBytes.value = null
    }

    val canPickProfilePicture: Boolean
        get() = ProfilePictureLauncher.isPickSupported
}
