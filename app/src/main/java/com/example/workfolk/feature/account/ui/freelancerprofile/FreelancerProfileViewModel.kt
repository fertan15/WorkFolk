package com.example.workfolk.feature.account.ui.freelancerprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class FreelancerProfileViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _title = MutableLiveData<Int>(
        R.string.profile_public_title
    )

    val title: LiveData<Int> = _title

    private val _description = MutableLiveData<Int>(
        R.string.profile_public_description
    )

    val description: LiveData<Int> = _description

    val freelancerId: LiveData<String> =
        savedStateHandle.getLiveData("freelancerId")
}