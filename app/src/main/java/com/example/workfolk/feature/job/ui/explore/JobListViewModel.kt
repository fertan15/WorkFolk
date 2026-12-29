package com.example.workfolk.feature.job.ui.explore

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class JobListViewModel : ViewModel() {

    private val _title = MutableLiveData<Int>(R.string.title_explore_jobs)

    val title: LiveData<Int> = _title
}
