package com.example.workfolk.feature.account.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentMyProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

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

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.account_logout)
            .setMessage(R.string.confirm_logout)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_logout) { _, _ ->

                viewModel.logout()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}