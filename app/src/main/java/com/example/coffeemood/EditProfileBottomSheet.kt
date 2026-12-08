package com.example.coffeemood

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.BottomSheetEditProfileBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import io.github.jan.supabase.exceptions.HttpRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditProfileBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetEditProfileBinding? = null
    private val binding get() = _binding!!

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

        binding.etEditName.setText(UserRepository.name)
        binding.etEditEmail.setText(UserRepository.email)
        // Почта это логин, её менять нельзя
        binding.etEditEmail.isEnabled = false
        binding.etEditEmail.alpha = 0.6f

        binding.btnCloseEdit.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { save() }
    }

    // Проверяет поля и сохраняет имя и (если нужно) новый пароль
    private fun save() {
        val name = binding.etEditName.text.toString().trim()
        val oldPassword = binding.etOldPassword.text.toString()
        val newPassword = binding.etNewPassword.text.toString()
        val repeatPassword = binding.etRepeatPassword.text.toString()

        binding.etEditName.error = null
        binding.etOldPassword.error = null
        binding.etNewPassword.error = null
        binding.etRepeatPassword.error = null

        var isValid = true

        if (name.isEmpty()) {
            binding.etEditName.error = getString(R.string.error_empty_field)
            isValid = false
        }

        // Пароль меняем, только если заполнено хотя бы одно из трёх полей
        val changePassword = oldPassword.isNotEmpty() || newPassword.isNotEmpty() || repeatPassword.isNotEmpty()
        if (changePassword) {
            if (oldPassword.isEmpty()) {
                binding.etOldPassword.error = getString(R.string.error_old_password_empty)
                isValid = false
            }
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

        val appContext = requireContext().applicationContext
        setBusy(true)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Сначала проверяем старый пароль (повторным входом)
                if (changePassword && !UserRepository.verifyPassword(oldPassword)) {
                    _binding?.etOldPassword?.error = getString(R.string.error_old_password_wrong)
                    return@launch
                }

                if (name != UserRepository.name) UserRepository.updateName(name)
                if (changePassword) UserRepository.changePassword(newPassword)

                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf())
                Toast.makeText(appContext, R.string.profile_saved, Toast.LENGTH_SHORT).show()
                dismiss()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpRequestException) {
                Toast.makeText(appContext, R.string.common_no_internet, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("Profile", "Не удалось сохранить профиль", e)
                Toast.makeText(appContext, R.string.error_generic, Toast.LENGTH_SHORT).show()
            } finally {
                if (_binding != null) setBusy(false)
            }
        }
    }

    // Пока идёт запрос, кнопка «Сохранить» отключена
    private fun setBusy(busy: Boolean) {
        binding.btnSave.isEnabled = !busy
        binding.btnSave.alpha = if (busy) 0.5f else 1f
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "profile_changed"
    }
}