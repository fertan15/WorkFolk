package com.example.workfolk.feature.account.ui.freelancerprofile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentFreelancerProfileBinding

class FreelancerProfileFragment :
    Fragment(R.layout.fragment_freelancer_profile) {

    private var _binding: FragmentFreelancerProfileBinding? = null

    private val binding get() = _binding!!

    private val viewModel: FreelancerProfileViewModel by viewModels()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentFreelancerProfileBinding.bind(view)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {

        viewModel.title.observe(viewLifecycleOwner) {
            binding.tvTitle.setText(it)
        }

        viewModel.description.observe(viewLifecycleOwner) {
            binding.tvDescription.setText(it)
        }

        viewModel.freelancerId.observe(viewLifecycleOwner) { id ->

            binding.tvFreelancerId.text = getString(
                R.string.profile_public_id,
                id
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}