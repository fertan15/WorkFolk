package com.example.workfolk.feature.account.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.workfolk.BuildConfig
import com.example.workfolk.R
import com.example.workfolk.core.model.User
import com.example.workfolk.core.utils.ImageUtils
import com.example.workfolk.databinding.FragmentMyProfileBinding
import com.example.workfolk.feature.account.navigation.AccountNavigator
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

class MyProfileFragment :
    Fragment(R.layout.fragment_my_profile) {

    private var _binding: FragmentMyProfileBinding? = null

    private val binding get() = _binding!!

    private val viewModel: MyProfileViewModel by viewModels()

    private var refreshOnReturn = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMyProfileBinding.bind(view)

        setupListeners()

        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnEditProfile.setOnClickListener {

            refreshOnReturn = true

            AccountNavigator.openEditProfile(
                findNavController()
            )
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.btnErrorLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.loadProfile()
        }


        if (BuildConfig.DEBUG) {

            binding.ivAvatar.setOnLongClickListener {

                AccountNavigator.openFreelancerProfile(
                    findNavController(),
                    "f2738334-af33-4d2a-a6b8-5bdb9121e30a"
                )

                true
            }
        }

    }

    private fun observeViewModel() {

        viewModel.user.observe(viewLifecycleOwner) { user ->

            if (user != null) {
                displayProfile(user)
            }

            updateScreenState()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {

            updateScreenState()
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->

            if (error != null) {

                if (viewModel.user.value != null) {

                    Snackbar.make(
                        binding.root,
                        getString(error),
                        Snackbar.LENGTH_LONG
                    ).setAction(
                        R.string.my_profile_retry
                    ) {
                        viewModel.refreshProfile()
                    }.show()

                    viewModel.clearError()

                } else {

                    binding.tvErrorMessage.setText(error)
                }
            }

            updateScreenState()
        }

        viewModel.isLoggedOut.observe(viewLifecycleOwner) { loggedOut ->

            if (loggedOut) {

                if (viewModel.sessionExpired) {

                    Toast.makeText(
                        requireContext(),
                        R.string.my_profile_session_expired,
                        Toast.LENGTH_LONG
                    ).show()
                }

                navigateToLogin()
            }
        }
    }

    private fun displayProfile(user: User) {

        binding.tvName.text = user.name

        binding.tvEmail.text = user.email

        val isFreelancer = user.role.equals(
            "FREELANCER",
            ignoreCase = true
        )

        binding.tvRole.setText(
            if (isFreelancer) {
                R.string.my_profile_freelancer
            } else {
                R.string.my_profile_client
            }
        )

        binding.tvBio.text = user.bio
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.my_profile_empty_bio)

        loadAvatar(user.avatarUrl)

        binding.layoutStatistics.isVisible = isFreelancer

        binding.cardSkills.isVisible = isFreelancer

        if (isFreelancer) {

            displayStatistics(user)

            displaySkills(user.skills.orEmpty())

        } else {

            binding.chipGroupSkills.removeAllViews()
        }
    }

    private fun loadAvatar(avatarUrl: String?) {

        if (avatarUrl.isNullOrBlank()) {

            binding.ivAvatar.scaleType =
                android.widget.ImageView.ScaleType.CENTER_INSIDE

            binding.ivAvatar.setImageResource(
                R.drawable.ic_profile
            )

        } else {

            binding.ivAvatar.scaleType =
                android.widget.ImageView.ScaleType.CENTER_CROP

            ImageUtils.loadAvatar(
                binding.ivAvatar,
                avatarUrl
            )
        }
    }

    private fun displayStatistics(user: User) {

        val reviewCount = user.reviewCount ?: 0

        val rating = user.ratingAvg ?: 0.0

        binding.tvReviewCount.text =
            reviewCount.toString()

        binding.tvRating.text = if (reviewCount > 0) {

            String.format(
                Locale.US,
                "%.1f",
                rating.toDouble()
            )

        } else {

            getString(R.string.my_profile_no_rating)
        }
    }

    private fun displaySkills(skills: List<String>) {

        binding.chipGroupSkills.removeAllViews()

        val validSkills = skills
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        binding.tvEmptySkills.isVisible =
            validSkills.isEmpty()

        binding.chipGroupSkills.isVisible =
            validSkills.isNotEmpty()

        validSkills.forEach { skill ->

            val chip = Chip(requireContext()).apply {

                text = skill

                isCheckable = false

                isClickable = false

                isCloseIconVisible = false

                setChipBackgroundColorResource(
                    R.color.wf_primary_light
                )

                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.wf_primary_dark
                    )
                )

                chipStrokeWidth = 0f

                textSize = 13f
            }

            binding.chipGroupSkills.addView(chip)
        }
    }

    private fun updateScreenState() {

        val hasUser = viewModel.user.value != null

        val loading = viewModel.isLoading.value == true

        val hasError = viewModel.errorMessage.value != null

        binding.scrollContent.isVisible = hasUser

        binding.layoutLoading.isVisible =
            loading && !hasUser

        binding.progressRefresh.isVisible =
            loading && hasUser

        binding.layoutError.isVisible =
            !loading && !hasUser && hasError

        binding.btnRetry.isEnabled = !loading
    }

    private fun showLogoutDialog() {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.my_profile_logout_title)
            .setMessage(R.string.my_profile_logout_message)
            .setNegativeButton(
                R.string.my_profile_cancel,
                null
            )
            .setPositiveButton(
                R.string.my_profile_logout
            ) { _, _ ->

                viewModel.logout()
            }
            .show()
    }

    private fun navigateToLogin() {

        val navController = findNavController()

        if (
            navController.currentDestination?.id ==
            R.id.myProfileFragment
        ) {

            navController.navigate(
                R.id.action_profile_to_login
            )
        }
    }

    override fun onResume() {
        super.onResume()

        if (refreshOnReturn) {

            refreshOnReturn = false

            viewModel.refreshProfile()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        _binding = null
    }
}