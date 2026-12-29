package com.example.workfolk.feature.account.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class MyProfileViewModel : ViewModel() {

    private val _title = MutableLiveData<Int>(R.string.title_profile)

    val title: LiveData<Int> = _title
}
