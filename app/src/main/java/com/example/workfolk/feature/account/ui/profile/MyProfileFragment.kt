package com.example.workfolk.feature.account.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentMyProfileBinding
import com.example.workfolk.shared.dialog.DialogUtils
import androidx.navigation.fragment.findNavController
import com.example.workfolk.feature.account.navigation.AccountNavigator
class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {

    private var _binding: FragmentMyProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: MyProfileViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMyProfileBinding.bind(view)
        viewModel = ViewModelProvider(this)[MyProfileViewModel::class.java]
        setupProfileNavigation()
        setupObserver()
        viewModel.loadProfile()

        binding.btnLogout.setOnClickListener {

            showLogoutDialog()
        }
    }

    private fun setupObserver() {

        viewModel.name.observe(viewLifecycleOwner) {

            binding.tvName.text = it
        }

        viewModel.role.observe(viewLifecycleOwner) {

            binding.tvRole.text = it
        }

        viewModel.logoutSuccess.observe(viewLifecycleOwner) {

            if (it) {

                findNavController().navigate(
                    R.id.action_profile_to_login
                )
            }
        }

        viewModel.error.observe(viewLifecycleOwner) {

            Toast.makeText(
                requireContext(),
                it,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showLogoutDialog() {

        DialogUtils.showLogoutDialog(requireContext()) {
            viewModel.logout()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupProfileNavigation() {

        binding.btnEditProfile.setOnClickListener {

            AccountNavigator.openEditProfile(
                findNavController()
            )
        }

        binding.btnViewFreelancerProfile.setOnClickListener {

            AccountNavigator.openFreelancerProfile(
                findNavController(),
                "123e4567-e89b-12d3-a456-426614174000"
            )
        }
    }
}