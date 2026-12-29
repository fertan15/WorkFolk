package com.example.workfolk.feature.gig.ui.explore

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class GigListViewModel : ViewModel() {

    private val _title = MutableLiveData<Int>(R.string.title_explore_gigs)

    val title: LiveData<Int> = _title
}
