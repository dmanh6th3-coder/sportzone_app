package com.devpro.sportzone.feature.customer.profile.presentation

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.model.UserProfile
import com.devpro.sportzone.core.domain.usecase.user.GetUserProfileUseCase
import com.devpro.sportzone.core.domain.usecase.user.UpdateUserAvatarUseCase
import com.devpro.sportzone.core.domain.usecase.user.UpdateUserProfileUseCase
import com.devpro.sportzone.core.repository.CloudinaryRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val updateUserAvatarUseCase: UpdateUserAvatarUseCase,
    private val cloudinaryRepository: CloudinaryRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _userProfileState = MutableStateFlow<Resource<UserProfile>>(Resource.Loading())
    val userProfileState: StateFlow<Resource<UserProfile>> = _userProfileState.asStateFlow()

    private val _updateProfileState = MutableSharedFlow<Resource<Unit>>()
    val updateProfileState: SharedFlow<Resource<Unit>> = _updateProfileState.asSharedFlow()

    private val _avatarUploadState = MutableSharedFlow<Resource<String>>()
    val avatarUploadState: SharedFlow<Resource<String>> = _avatarUploadState.asSharedFlow()

    val currentUid: String?
        get() = firebaseAuth.currentUser?.uid

    val currentEmail: String
        get() = firebaseAuth.currentUser?.email.orEmpty()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val uid = currentUid ?: run {
            _userProfileState.value = Resource.Error("Chưa đăng nhập")
            return
        }

        viewModelScope.launch {
            getUserProfileUseCase(uid).collect { resource ->
                _userProfileState.value = resource
            }
        }
    }

    fun updateAccountInfo(name: String, phone: String, dob: String, address: String) {
        val uid = currentUid ?: return
        viewModelScope.launch {
            _updateProfileState.emit(Resource.Loading())
            val result = updateUserProfileUseCase(uid, name, phone, dob, address)
            _updateProfileState.emit(result)
        }
    }

    fun uploadAvatar(contentResolver: ContentResolver, cacheDir: File, uri: Uri) {
        val uid = currentUid ?: return
        viewModelScope.launch {
            _avatarUploadState.emit(Resource.Loading())
            val uploadResult = cloudinaryRepository.uploadImage(contentResolver, cacheDir, uri)
            if (uploadResult.isSuccess) {
                val imageUrl = uploadResult.getOrNull()?.secure_url.orEmpty()
                val updateResult = updateUserAvatarUseCase(uid, imageUrl)
                if (updateResult is Resource.Success) {
                    _avatarUploadState.emit(Resource.Success(imageUrl))
                } else {
                    _avatarUploadState.emit(Resource.Error(updateResult.message ?: "Lỗi lưu ảnh đại diện"))
                }
            } else {
                _avatarUploadState.emit(
                    Resource.Error(uploadResult.exceptionOrNull()?.message ?: "Lỗi tải ảnh lên cloud")
                )
            }
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }
}

