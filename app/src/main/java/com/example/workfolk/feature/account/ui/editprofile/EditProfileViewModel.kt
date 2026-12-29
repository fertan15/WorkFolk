package com.example.workfolk.feature.account.ui.editprofile

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.workfolk.R
import com.example.workfolk.core.model.User
import com.example.workfolk.core.utils.AvatarUtils
import com.example.workfolk.feature.account.data.repository.AuthRepository
import com.example.workfolk.feature.account.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class EditProfileViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ProfileRepository()

    private val authRepository = AuthRepository()

    private val _user = MutableLiveData<User?>()

    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData(false)

    val isLoading: LiveData<Boolean> = _isLoading

    private val _isSaving = MutableLiveData(false)

    val isSaving: LiveData<Boolean> = _isSaving

    private val _isReadingPhoto = MutableLiveData(false)

    val isReadingPhoto: LiveData<Boolean> = _isReadingPhoto

    private val _selectedAvatar =
        MutableLiveData<AvatarUtils.AvatarData?>(null)

    val selectedAvatar: LiveData<AvatarUtils.AvatarData?> =
        _selectedAvatar

    private val _errorMessage = MutableLiveData<Int?>()

    val errorMessage: LiveData<Int?> = _errorMessage

    private val _saveSuccess = MutableLiveData(false)

    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _sessionExpired = MutableLiveData(false)

    val sessionExpired: LiveData<Boolean> = _sessionExpired

    var draftName = ""
        private set

    var draftBio = ""
        private set

    var draftSkills = ""
        private set

    private var originalUser: User? = null

    init {
        loadProfile()
    }

    fun loadProfile() {

        if (_isLoading.value == true) return

        _isLoading.value = true

        _errorMessage.value = null

        viewModelScope.launch {

            try {

                val result = repository.getMyProfile()

                originalUser = result

                draftName = result.name

                draftBio = result.bio.orEmpty()

                draftSkills = result.skills
                    .orEmpty()
                    .joinToString(", ")

                _user.value = result

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                handleError(
                    e,
                    R.string.edit_profile_load_failed
                )

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun updateDraft(
        name: String,
        bio: String,
        skills: String
    ) {

        draftName = name

        draftBio = bio

        draftSkills = skills
    }

    fun isFreelancer(): Boolean {

        return originalUser?.role.equals(
            "FREELANCER",
            ignoreCase = true
        )
    }

    fun parseSkills(text: String): List<String> {

        return text.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    fun selectPhoto(uri: Uri) {

        if (
            _isSaving.value == true ||
            _isReadingPhoto.value == true
        ) {
            return
        }

        _isReadingPhoto.value = true

        _errorMessage.value = null

        viewModelScope.launch {

            try {

                val avatar = withContext(Dispatchers.IO) {

                    AvatarUtils.readImage(
                        getApplication<Application>()
                            .contentResolver,
                        uri
                    )
                }

                _selectedAvatar.value = avatar

            } catch (e: CancellationException) {

                throw e

            } catch (e: AvatarUtils.FileTooLargeException) {

                _errorMessage.value =
                    R.string.edit_profile_photo_too_large

            } catch (e: AvatarUtils.InvalidImageException) {

                _errorMessage.value =
                    R.string.edit_profile_invalid_photo

            } catch (e: Exception) {

                _errorMessage.value =
                    R.string.edit_profile_photo_failed

            } finally {

                _isReadingPhoto.value = false
            }
        }
    }

    fun undoPhotoSelection() {

        _selectedAvatar.value = null

        _errorMessage.value = null
    }

    fun hasChanges(): Boolean {

        val original = originalUser ?: return false

        val nameChanged =
            draftName.trim() != original.name

        val bioChanged =
            draftBio.trim() != original.bio.orEmpty()

        val skillsChanged = isFreelancer() &&
                parseSkills(draftSkills) !=
                original.skills.orEmpty()

        return nameChanged ||
                bioChanged ||
                skillsChanged ||
                _selectedAvatar.value != null
    }

    fun saveProfile() {

        if (
            _isSaving.value == true ||
            _isReadingPhoto.value == true
        ) {
            return
        }

        val original = originalUser ?: return

        val name = draftName.trim()

        val bio = draftBio.trim()

        val skills = parseSkills(draftSkills)

        val avatar = _selectedAvatar.value

        if (!hasChanges()) {

            _errorMessage.value =
                R.string.edit_profile_no_changes

            return
        }

        if (name.length !in 2..100) {

            _errorMessage.value =
                R.string.edit_profile_invalid_name

            return
        }

        if (bio.length > 1000) {

            _errorMessage.value =
                R.string.edit_profile_invalid_bio

            return
        }

        if (
            isFreelancer() &&
            (
                    skills.size > 20 ||
                            skills.any { it.length !in 1..50 }
                    )
        ) {

            _errorMessage.value =
                R.string.edit_profile_invalid_skills

            return
        }

        _isSaving.value = true

        _errorMessage.value = null

        viewModelScope.launch {

            var textSaved = false

            var uploadingPhoto = false

            try {

                val newName = name.takeIf {
                    it != original.name
                }

                val newBio = bio.takeIf {
                    it != original.bio.orEmpty()
                }

                val newSkills = skills.takeIf {
                    isFreelancer() &&
                            it != original.skills.orEmpty()
                }

                if (
                    newName != null ||
                    newBio != null ||
                    newSkills != null
                ) {

                    val updatedUser = repository.updateProfile(
                        name = newName,
                        bio = newBio,
                        skills = newSkills
                    )

                    originalUser = updatedUser

                    _user.value = updatedUser

                    textSaved = true
                }

                if (avatar != null) {

                    uploadingPhoto = true

                    val multipart =
                        AvatarUtils.createMultipart(avatar)

                    val updatedUser =
                        repository.uploadAvatar(multipart)

                    originalUser = updatedUser

                    _user.value = updatedUser

                    _selectedAvatar.value = null
                }

                _saveSuccess.value = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                when {

                    e is HttpException && e.code() == 401 -> {

                        handleError(
                            e,
                            R.string.edit_profile_failed
                        )
                    }

                    textSaved && uploadingPhoto -> {

                        _errorMessage.value =
                            R.string.edit_profile_partial_success
                    }

                    uploadingPhoto -> {

                        _errorMessage.value =
                            R.string.edit_profile_upload_failed
                    }

                    else -> {

                        handleError(
                            e,
                            R.string.edit_profile_failed
                        )
                    }
                }

            } finally {

                _isSaving.value = false
            }
        }
    }

    private suspend fun handleError(
        exception: Exception,
        defaultMessage: Int
    ) {

        when {

            exception is HttpException &&
                    exception.code() == 401 -> {

                try {

                    authRepository.logout()

                    _sessionExpired.value = true

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    _errorMessage.value = defaultMessage
                }
            }

            exception is IOException -> {

                _errorMessage.value =
                    R.string.edit_profile_network_error
            }

            else -> {

                _errorMessage.value = defaultMessage
            }
        }
    }

    fun consumeSaveSuccess() {
        _saveSuccess.value = false
    }
}