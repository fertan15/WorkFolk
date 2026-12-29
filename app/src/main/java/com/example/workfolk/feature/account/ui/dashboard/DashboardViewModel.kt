package com.example.workfolk.feature.account.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class DashboardViewModel : ViewModel() {

    private val _title = MutableLiveData<Int>(R.string.title_dashboard)

    val title: LiveData<Int> = _title
}
