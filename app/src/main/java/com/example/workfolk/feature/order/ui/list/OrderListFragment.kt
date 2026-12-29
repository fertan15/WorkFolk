package com.example.workfolk.feature.order.ui.list

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentOrderListBinding

class OrderListFragment : Fragment(R.layout.fragment_order_list) {

    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: OrderListViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentOrderListBinding.bind(view)

        viewModel = ViewModelProvider(this)[OrderListViewModel::class.java]

        viewModel.title.observe(viewLifecycleOwner) {
            binding.tvTitle.setText(it)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
