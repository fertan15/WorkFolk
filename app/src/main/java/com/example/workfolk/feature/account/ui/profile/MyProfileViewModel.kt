package com.example.workfolk.feature.account.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workfolk.feature.account.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MyProfileViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _name = MutableLiveData<String>()
    val name: LiveData<String> = _name

    private val _role = MutableLiveData<String>()
    val role: LiveData<String> = _role

    private val _logoutSuccess = MutableLiveData(false)
    val logoutSuccess: LiveData<Boolean> = _logoutSuccess

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadProfile() {

        viewModelScope.launch {

            _name.value = repository.getUserName() ?: "-"
            _role.value = repository.getRole() ?: "-"
        }
    }

    fun logout() {

        viewModelScope.launch {

            try {

                repository.logout()

                _logoutSuccess.value = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value = "Gagal menghapus sesi"
            }
        }
    }
}