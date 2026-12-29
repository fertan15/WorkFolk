package com.example.workfolk.feature.account.ui.login

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentLoginBinding

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: LoginViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentLoginBinding.bind(view)

        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        setupListener()
        setupObserver()

        viewModel.checkSession()
    }

    private fun setupListener() {

        binding.btnLogin.setOnClickListener {

            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (validateInput(email, password)) {
                viewModel.login(email, password)
            }
        }

        binding.tvRegister.setOnClickListener {

            findNavController().navigate(
                R.id.action_login_to_register
            )
        }

        binding.btnRetry.setOnClickListener {

            viewModel.checkSession(true)
        }
    }

    private fun setupObserver() {

        viewModel.loading.observe(viewLifecycleOwner) { loading ->

            binding.progressBar.isVisible = loading
            binding.btnLogin.isEnabled = !loading
            binding.tvRegister.isEnabled = !loading
            binding.btnRetry.isEnabled = !loading
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->

            binding.tvError.text = message
            binding.tvError.isVisible = !message.isNullOrBlank()
        }

        viewModel.retry.observe(viewLifecycleOwner) { retry ->

            binding.btnRetry.isVisible = retry
        }

        viewModel.success.observe(viewLifecycleOwner) { success ->

            if (success) {

                viewModel.resetSuccess()

                findNavController().navigate(
                    R.id.action_login_to_dashboard
                )
            }
        }
    }

    private fun validateInput(
        email: String,
        password: String
    ): Boolean {

        var valid = true

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        if (email.isBlank()) {

            binding.tilEmail.error = "Email wajib diisi"
            valid = false

        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            binding.tilEmail.error = "Format email tidak valid"
            valid = false
        }

        if (password.isBlank()) {

            binding.tilPassword.error = "Password wajib diisi"
            valid = false
        }

        return valid
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}