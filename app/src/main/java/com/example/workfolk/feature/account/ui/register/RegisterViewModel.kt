package com.example.workfolk.feature.account.ui.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workfolk.core.utils.AuthErrorHandler
import com.example.workfolk.feature.account.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _success = MutableLiveData(false)
    val success: LiveData<Boolean> = _success

    fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ) {

        if (_loading.value == true) return

        viewModelScope.launch {

            _loading.value = true
            _error.value = null

            try {

                repository.register(
                    name = name,
                    email = email,
                    password = password,
                    role = role
                )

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