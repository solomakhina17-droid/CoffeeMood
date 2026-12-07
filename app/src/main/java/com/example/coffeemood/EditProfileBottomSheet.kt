package com.example.coffeemood

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.os.bundleOf
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.BottomSheetEditProfileBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class EditProfileBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetEditProfileBinding? = null
    private val binding get() = _binding!!

    // Своя тема панели
    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Подставляем текущие данные
        binding.etEditName.setText(UserRepository.name)
        binding.etEditEmail.setText(UserRepository.email)

        binding.btnCloseEdit.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { save() }
    }

    // Проверяет поля и, если всё верно, сохраняет изменения
    private fun save() {
        val name = binding.etEditName.text.toString().trim()
        val email = binding.etEditEmail.text.toString().trim()
        val oldPassword = binding.etOldPassword.text.toString()
        val newPassword = binding.etNewPassword.text.toString()
        val repeatPassword = binding.etRepeatPassword.text.toString()

        // Сбрасываем прошлые ошибки
        binding.etEditName.error = null
        binding.etEditEmail.error = null
        binding.etOldPassword.error = null
        binding.etNewPassword.error = null
        binding.etRepeatPassword.error = null

        var isValid = true

        if (name.isEmpty()) {
            binding.etEditName.error = getString(R.string.error_empty_field)
            isValid = false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEditEmail.error = getString(R.string.error_email_invalid)
            isValid = false
        } else if (UserRepository.isEmailTakenByOther(email)) {
            binding.etEditEmail.error = getString(R.string.error_email_taken)
            isValid = false
        }

        // Пароль меняем, только если заполнено хотя бы одно из трёх полей
        val changePassword = oldPassword.isNotEmpty() || newPassword.isNotEmpty() || repeatPassword.isNotEmpty()
        if (changePassword) {
            // Сначала проверяем старый пароль
            if (oldPassword.isEmpty()) {
                binding.etOldPassword.error = getString(R.string.error_old_password_empty)
                isValid = false
            } else if (!UserRepository.checkPassword(oldPassword)) {
                binding.etOldPassword.error = getString(R.string.error_old_password_wrong)
                isValid = false
            }

            // Потом новый пароль
            if (newPassword.length < 6) {
                binding.etNewPassword.error = getString(R.string.error_password_short)
                isValid = false
            } else if (newPassword == oldPassword) {
                binding.etNewPassword.error = getString(R.string.error_password_same)
                isValid = false
            }

            if (repeatPassword != newPassword) {
                binding.etRepeatPassword.error = getString(R.string.error_password_mismatch)
                isValid = false
            }
        }

        if (!isValid) return

        UserRepository.update(name, email)
        if (changePassword) UserRepository.changePassword(newPassword)

        // Сообщаем экрану профиля, что данные изменились
        parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf())
        Toast.makeText(requireContext(), R.string.profile_saved, Toast.LENGTH_SHORT).show()
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "profile_changed"
    }
}