package com.example.workfolk.feature.account.ui.editprofile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentEditProfileBinding

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {

    private var _binding: FragmentEditProfileBinding? = null

    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentEditProfileBinding.bind(view)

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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}