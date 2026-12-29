package com.example.workfolk.feature.gig.ui.explore

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentGigListBinding

class GigListFragment : Fragment(R.layout.fragment_gig_list) {

    private var _binding: FragmentGigListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: GigListViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentGigListBinding.bind(view)

        viewModel = ViewModelProvider(this)[GigListViewModel::class.java]

        viewModel.title.observe(viewLifecycleOwner) {
            binding.tvTitle.setText(it)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
