package com.example.workfolk.feature.account.ui.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentMyProfileBinding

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

        viewModel.title.observe(viewLifecycleOwner) {
            binding.tvTitle.setText(it)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
