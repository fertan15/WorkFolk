package com.example.workfolk

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.workfolk.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupWindowInsets()
        setupNavigation()
    }

    private fun setupWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(
            binding.root
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            val keyboard = insets.getInsets(
                WindowInsetsCompat.Type.ime()
            )

            val bottomPadding = if (
                binding.bottomNavigation.isVisible
            ) {
                0
            } else {
                maxOf(systemBars.bottom, keyboard.bottom)
            }

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                bottomPadding
            )

            insets
        }
    }

    private fun setupNavigation() {

        val navHostFragment =
            supportFragmentManager.findFragmentById(
                R.id.navHostFragment
            ) as NavHostFragment

        val navController = navHostFragment.navController

        val mainPages = setOf(
            R.id.dashboardFragment,
            R.id.gigListFragment,
            R.id.jobListFragment,
            R.id.orderListFragment,
            R.id.myProfileFragment
        )

        binding.bottomNavigation.setOnItemSelectedListener { item ->

            if (navController.currentDestination?.id != item.itemId) {

                if (item.itemId == R.id.dashboardFragment) {

                    navController.popBackStack(
                        R.id.dashboardFragment,
                        false
                    )

                } else {

                    navController.navigate(
                        item.itemId,
                        null,
                        navOptions {

                            launchSingleTop = true

                            popUpTo(R.id.dashboardFragment) {
                                inclusive = false
                            }
                        }
                    )
                }
            }

            true
        }

        navController.addOnDestinationChangedListener {
                _, destination, _ ->

            val showNavigation = destination.id in mainPages

            binding.bottomNavigation.isVisible = showNavigation

            if (showNavigation) {

                binding.bottomNavigation.menu
                    .findItem(destination.id)
                    ?.isChecked = true
            }

            ViewCompat.requestApplyInsets(binding.root)
        }
    }
}