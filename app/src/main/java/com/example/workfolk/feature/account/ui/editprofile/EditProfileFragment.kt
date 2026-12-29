package com.example.workfolk.feature.account.ui.editprofile

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import coil.load
import coil.transform.CircleCropTransformation
import com.example.workfolk.R
import com.example.workfolk.core.model.User
import com.example.workfolk.core.utils.ImageUtils
import com.example.workfolk.databinding.FragmentEditProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class EditProfileFragment :
    Fragment(R.layout.fragment_edit_profile) {

    private var _binding: FragmentEditProfileBinding? = null

    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()

    private var formInitialized = false

    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {
            viewModel.selectPhoto(uri)
        }
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentEditProfileBinding.bind(view)

        setupListeners()

        setupBackPressed()

        observeViewModel()
    }

    private fun setupListeners() {

        binding.btnBack.setOnClickListener {
            confirmExit()
        }

        binding.btnCancel.setOnClickListener {
            confirmExit()
        }

        binding.btnChangePhoto.setOnClickListener {
            openPhotoPicker()
        }

        binding.btnUndoPhoto.setOnClickListener {
            viewModel.undoPhotoSelection()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.loadProfile()
        }

        binding.btnSave.setOnClickListener {

            updateDraft()

            if (validateInput()) {
                viewModel.saveProfile()
            }
        }

        binding.etName.doAfterTextChanged {

            binding.tilName.error = null

            updateDraft()
        }

        binding.etBio.doAfterTextChanged {

            binding.tilBio.error = null

            updateDraft()
        }

        binding.etSkills.doAfterTextChanged {

            binding.tilSkills.error = null

            updateDraft()
        }
    }

    private fun setupBackPressed() {

        requireActivity()
            .onBackPressedDispatcher
            .addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {

                    override fun handleOnBackPressed() {
                        confirmExit()
                    }
                }
            )
    }

    private fun observeViewModel() {

        viewModel.user.observe(viewLifecycleOwner) { user ->

            if (user != null) {

                if (!formInitialized) {
                    displayProfile(user)
                }

                if (viewModel.selectedAvatar.value == null) {
                    displayOriginalAvatar(user.avatarUrl)
                }
            }

            updateScreenState()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {

            updateScreenState()
        }

        viewModel.isSaving.observe(viewLifecycleOwner) {

            updateScreenState()
        }

        viewModel.isReadingPhoto.observe(viewLifecycleOwner) {

            updateScreenState()
        }

        viewModel.selectedAvatar.observe(
            viewLifecycleOwner
        ) { avatar ->

            binding.btnUndoPhoto.isVisible = avatar != null

            if (avatar != null) {

                binding.ivAvatar.scaleType =
                    ImageView.ScaleType.CENTER_CROP

                binding.ivAvatar.load(avatar.bytes) {

                    crossfade(true)

                    transformations(
                        CircleCropTransformation()
                    )

                    error(R.drawable.ic_profile)
                }

            } else {

                displayOriginalAvatar(
                    viewModel.user.value?.avatarUrl
                )
            }
        }

        viewModel.errorMessage.observe(
            viewLifecycleOwner
        ) { error ->

            binding.tvSaveError.isVisible =
                error != null && viewModel.user.value != null

            if (error != null) {

                if (viewModel.user.value == null) {

                    binding.tvError.setText(error)

                } else {

                    binding.tvSaveError.setText(error)

                    Snackbar.make(
                        binding.root,
                        getString(error),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }

            updateScreenState()
        }

        viewModel.saveSuccess.observe(
            viewLifecycleOwner
        ) { success ->

            if (success) {

                viewModel.consumeSaveSuccess()

                Toast.makeText(
                    requireContext(),
                    R.string.edit_profile_success,
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }
        }

        viewModel.sessionExpired.observe(
            viewLifecycleOwner
        ) { expired ->

            if (expired) {

                Toast.makeText(
                    requireContext(),
                    R.string.my_profile_session_expired,
                    Toast.LENGTH_LONG
                ).show()

                findNavController().navigate(
                    R.id.loginFragment,
                    null,
                    navOptions {
                        popUpTo(R.id.nav_graph) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                )
            }
        }
    }

    private fun displayProfile(user: User) {

        formInitialized = false

        binding.etName.setText(
            viewModel.draftName
        )

        binding.etEmail.setText(
            user.email
        )

        binding.etBio.setText(
            viewModel.draftBio
        )

        binding.etSkills.setText(
            viewModel.draftSkills
        )

        val isFreelancer = viewModel.isFreelancer()

        binding.etRole.setText(
            getString(
                if (isFreelancer) {
                    R.string.my_profile_freelancer
                } else {
                    R.string.my_profile_client
                }
            )
        )

        binding.tilSkills.isVisible = isFreelancer

        formInitialized = true
    }

    private fun displayOriginalAvatar(
        avatarUrl: String?
    ) {

        if (avatarUrl.isNullOrBlank()) {

            binding.ivAvatar.scaleType =
                ImageView.ScaleType.CENTER_INSIDE

            binding.ivAvatar.load(
                R.drawable.ic_profile
            )

        } else {

            binding.ivAvatar.scaleType =
                ImageView.ScaleType.CENTER_CROP

            ImageUtils.loadAvatar(
                binding.ivAvatar,
                avatarUrl
            )
        }
    }

    private fun updateDraft() {

        if (!formInitialized || _binding == null) {
            return
        }

        viewModel.updateDraft(
            name = binding.etName.text.toString(),
            bio = binding.etBio.text.toString(),
            skills = binding.etSkills.text.toString()
        )
    }

    private fun openPhotoPicker() {

        photoPicker.launch(
            PickVisualMediaRequest(
                ActivityResultContracts
                    .PickVisualMedia
                    .ImageOnly
            )
        )
    }

    private fun validateInput(): Boolean {

        val name = binding.etName.text
            .toString()
            .trim()

        val bio = binding.etBio.text
            .toString()
            .trim()

        val skills = viewModel.parseSkills(
            binding.etSkills.text.toString()
        )

        binding.tilName.error = null

        binding.tilBio.error = null

        binding.tilSkills.error = null

        if (name.length !in 2..100) {

            binding.tilName.error = getString(
                R.string.edit_profile_invalid_name
            )

            binding.etName.requestFocus()

            return false
        }

        if (bio.length > 1000) {

            binding.tilBio.error = getString(
                R.string.edit_profile_invalid_bio
            )

            binding.etBio.requestFocus()

            return false
        }

        if (viewModel.isFreelancer()) {

            if (
                skills.size > 20 ||
                skills.any { it.length !in 1..50 }
            ) {

                binding.tilSkills.error = getString(
                    R.string.edit_profile_invalid_skills
                )

                binding.etSkills.requestFocus()

                return false
            }
        }

        return true
    }

    private fun updateScreenState() {

        val loading =
            viewModel.isLoading.value == true

        val saving =
            viewModel.isSaving.value == true

        val readingPhoto =
            viewModel.isReadingPhoto.value == true

        val hasUser =
            viewModel.user.value != null

        val hasError =
            viewModel.errorMessage.value != null

        val busy = saving || readingPhoto

        binding.scrollContent.isVisible = hasUser

        binding.layoutLoading.isVisible =
            loading && !hasUser

        binding.layoutError.isVisible =
            !loading && !hasUser && hasError

        binding.progressSaving.isVisible = busy

        binding.btnSave.isEnabled = !busy

        binding.btnCancel.isEnabled = !busy

        binding.btnBack.isEnabled = !busy

        binding.btnChangePhoto.isEnabled = !busy

        binding.btnUndoPhoto.isEnabled = !busy

        binding.etName.isEnabled = !busy

        binding.etBio.isEnabled = !busy

        binding.etSkills.isEnabled = !busy

        binding.btnSave.setText(
            when {

                saving -> R.string.edit_profile_saving

                readingPhoto ->
                    R.string.edit_profile_reading_photo

                else -> R.string.edit_profile_save
            }
        )
    }

    private fun confirmExit() {

        if (
            viewModel.isSaving.value == true ||
            viewModel.isReadingPhoto.value == true
        ) {
            return
        }

        updateDraft()

        if (!viewModel.hasChanges()) {

            findNavController().popBackStack()

            return
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_profile_discard_title)
            .setMessage(R.string.edit_profile_discard_message)
            .setNegativeButton(
                R.string.edit_profile_continue,
                null
            )
            .setPositiveButton(
                R.string.edit_profile_discard
            ) { _, _ ->

                findNavController().popBackStack()
            }
            .show()
    }

    override fun onDestroyView() {

        super.onDestroyView()

        formInitialized = false

        _binding = null
    }
}