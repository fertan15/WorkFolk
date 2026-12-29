package com.example.workfolk.feature.account.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workfolk.R
import com.example.workfolk.core.model.User
import com.example.workfolk.feature.account.data.repository.AuthRepository
import com.example.workfolk.feature.account.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class MyProfileViewModel : ViewModel() {

    private val profileRepository = ProfileRepository()

    private val authRepository = AuthRepository()

    private val _user = MutableLiveData<User?>()

    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData(false)

    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<Int?>()

    val errorMessage: LiveData<Int?> = _errorMessage

    private val _isLoggedOut = MutableLiveData(false)

    val isLoggedOut: LiveData<Boolean> = _isLoggedOut

    private var profileJob: Job? = null

    private var loggingOut = false

    var sessionExpired = false
        private set

    init {
        loadProfile()
    }

    fun loadProfile() {

        if (profileJob?.isActive == true || loggingOut) {
            return
        }

        profileJob = viewModelScope.launch {

            _isLoading.value = true

            _errorMessage.value = null

            try {

                val result = profileRepository.getMyProfile()

                if (!loggingOut) {
                    _user.value = result
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                if (e.code() == 401) {

                    sessionExpired = true

                    logout()

                } else {

                    _errorMessage.value =
                        R.string.my_profile_error_message
                }

            } catch (e: SocketTimeoutException) {

                _errorMessage.value =
                    R.string.my_profile_timeout

            } catch (e: IOException) {

                _errorMessage.value =
                    R.string.my_profile_network_error

            } catch (e: Exception) {

                _errorMessage.value =
                    R.string.my_profile_error_message

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun refreshProfile() {
        loadProfile()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun logout() {

        if (loggingOut) return

        loggingOut = true

        profileJob?.cancel()

        viewModelScope.launch {

            try {

                authRepository.logout()

                _user.value = null

                _errorMessage.value = null

                _isLoggedOut.value = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                loggingOut = false

                _errorMessage.value =
                    R.string.my_profile_error_message
            }
        }
    }
}