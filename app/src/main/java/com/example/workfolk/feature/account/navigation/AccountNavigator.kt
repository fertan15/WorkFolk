package com.example.workfolk.feature.account.navigation

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.navOptions

object AccountNavigator {

    fun openEditProfile(navController: NavController) {

        val uri = Uri.parse(
            "workfolk://account/edit-profile"
        )

        navController.navigate(
            uri,
            navOptions {
                launchSingleTop = true
            }
        )
    }

    fun openFreelancerProfile(
        navController: NavController,
        freelancerId: String
    ) {

        if (freelancerId.isBlank()) return

        val uri = Uri.Builder()
            .scheme("workfolk")
            .authority("account")
            .appendPath("freelancer")
            .appendPath(freelancerId)
            .build()

        navController.navigate(
            uri,
            navOptions {
                launchSingleTop = true
            }
        )
    }
}