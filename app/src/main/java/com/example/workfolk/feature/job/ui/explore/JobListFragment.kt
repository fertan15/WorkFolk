package com.example.workfolk.feature.job.ui.explore

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentJobListBinding

class JobListFragment : Fragment(R.layout.fragment_job_list) {

    private var _binding: FragmentJobListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: JobListViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentJobListBinding.bind(view)

        viewModel = ViewModelProvider(this)[JobListViewModel::class.java]

        viewModel.title.observe(viewLifecycleOwner) {
            binding.tvTitle.setText(it)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
