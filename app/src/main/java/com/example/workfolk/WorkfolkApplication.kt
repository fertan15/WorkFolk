package com.example.workfolk

import android.app.Application
import com.example.workfolk.core.network.RetrofitClient

class WorkfolkApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        RetrofitClient.initialize(this)
    }
}