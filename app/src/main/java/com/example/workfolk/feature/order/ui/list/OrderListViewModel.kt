package com.example.workfolk.feature.order.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.workfolk.R

class OrderListViewModel : ViewModel() {

    private val _title = MutableLiveData<Int>(R.string.title_orders)

    val title: LiveData<Int> = _title
}
