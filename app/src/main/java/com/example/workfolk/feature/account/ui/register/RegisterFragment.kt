package com.example.workfolk.feature.account.ui.register

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.workfolk.R
import com.example.workfolk.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: RegisterViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRegisterBinding.bind(view)

        viewModel = ViewModelProvider(this)[RegisterViewModel::class.java]

        setupListener()
        setupObserver()
    }

    private fun setupListener() {

        binding.btnRegister.setOnClickListener {

            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword =
                binding.etConfirmPassword.text.toString()

            val role = when (binding.rgRole.checkedRadioButtonId) {

                R.id.rbClient -> "CLIENT"

                R.id.rbFreelancer -> "FREELANCER"

                else -> ""
            }

            if (
                validateInput(
                    name,
                    email,
                    password,
                    confirmPassword,
                    role
                )
            ) {

                viewModel.register(
                    name,
                    email,
                    password,
                    role
                )
            }
        }

        binding.tvLogin.setOnClickListener {

            findNavController().popBackStack()
        }

        binding.rgRole.setOnCheckedChangeListener { _, _ ->

            binding.tvRoleError.isVisible = false
        }
    }

    private fun setupObserver() {

        viewModel.loading.observe(viewLifecycleOwner) { loading ->

            binding.progressBar.isVisible = loading
            binding.btnRegister.isEnabled = !loading
            binding.tvLogin.isEnabled = !loading
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->

            binding.tvError.text = message
            binding.tvError.isVisible = !message.isNullOrBlank()
        }

        viewModel.success.observe(viewLifecycleOwner) { success ->

            if (success) {

                viewModel.resetSuccess()

                findNavController().navigate(
                    R.id.action_register_to_dashboard
                )
            }
        }
    }

    private fun validateInput(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        role: String
    ): Boolean {

        var valid = true

        binding.tilName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
        binding.tvRoleError.isVisible = false

        if (name.length !in 2..100) {

            binding.tilName.error =
                "Nama harus terdiri dari 2–100 karakter"

            valid = false
        }

        if (email.isBlank()) {

            binding.tilEmail.error = "Email wajib diisi"
            valid = false

        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            binding.tilEmail.error = "Format email tidak valid"
            valid = false
        }

        if (password.length !in 8..100) {

            binding.tilPassword.error =
                "Password harus terdiri dari 8–100 karakter"

            valid = false
        }

        if (confirmPassword.isBlank()) {

            binding.tilConfirmPassword.error =
                "Konfirmasi password wajib diisi"

            valid = false

        } else if (password != confirmPassword) {

            binding.tilConfirmPassword.error =
                "Password tidak sama"

            valid = false
        }

        if (role.isBlank()) {

            binding.tvRoleError.text =
                "Silakan pilih role terlebih dahulu"

            binding.tvRoleError.isVisible = true

            valid = false
        }

        return valid
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}