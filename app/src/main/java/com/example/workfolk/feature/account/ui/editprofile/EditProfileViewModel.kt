package com.example.workfolk.feature.account.ui.editprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class EditProfileViewModel : ViewModel() {

    private val _title = MutableLiveData<Int>(
        R.string.profile_edit_title
    )

    val title: LiveData<Int> = _title

    private val _description = MutableLiveData<Int>(
        R.string.profile_edit_description
    )

    val description: LiveData<Int> = _description
}