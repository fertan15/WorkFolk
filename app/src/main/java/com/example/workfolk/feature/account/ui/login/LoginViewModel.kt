package com.example.workfolk.feature.account.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workfolk.core.utils.AuthErrorHandler
import com.example.workfolk.feature.account.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _success = MutableLiveData(false)
    val success: LiveData<Boolean> = _success

    private val _retry = MutableLiveData(false)
    val retry: LiveData<Boolean> = _retry

    private var sessionChecked = false

    fun checkSession(force: Boolean = false) {

        if (_loading.value == true) return

        if (sessionChecked && !force) return

        sessionChecked = true

        viewModelScope.launch {

            _loading.value = true
            _error.value = null
            _retry.value = false

            try {

                if (repository.isLoggedIn()) {

                    repository.getCurrentUser()

                    _success.value = true
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (e is HttpException && e.code() == 401) {

                    _error.value = "Sesi telah berakhir. Silakan login kembali."

                } else {

                    _error.value = AuthErrorHandler.getMessage(e)
                    _retry.value = true
                }

            } finally {

                _loading.value = false
            }
        }
    }

    fun login(email: String, password: String) {

        if (_loading.value == true) return

        viewModelScope.launch {

            _loading.value = true
            _error.value = null
            _retry.value = false

            try {

                repository.login(email, password)

                _success.value = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value = AuthErrorHandler.getMessage(e)

            } finally {

                _loading.value = false
            }
        }
    }

    fun resetSuccess() {
        _success.value = false
    }
}