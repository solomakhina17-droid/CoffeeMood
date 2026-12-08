package com.example.coffeemood

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.BottomSheetForgotPasswordBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ForgotPasswordBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetForgotPasswordBinding? = null
    private val binding get() = _binding!!

    // Почта, на которую отправлен код
    private var email: String = ""

    override fun getTheme(): Int = R.style.Theme_CoffeeMood_BottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetForgotPasswordBinding.inflate(inflater, container, false)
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

        binding.etForgotEmail.setText(requireArguments().getString(ARG_EMAIL).orEmpty())

        binding.btnCloseForgot.setOnClickListener { dismiss() }
        binding.btnForgotSend.setOnClickListener { sendCode(isResend = false) }
        binding.tvForgotResend.setOnClickListener { sendCode(isResend = true) }
        binding.btnForgotConfirm.setOnClickListener { confirm() }
    }

    // Отправляет код на почту
    private fun sendCode(isResend: Boolean) {
        val typed = if (isResend) email else binding.etForgotEmail.text.toString().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(typed).matches()) {
            binding.etForgotEmail.error = getString(R.string.error_email_invalid)
            return
        }

        setBusy(true)
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                UserRepository.sendResetCode(typed)
                email = typed
                showCodeStep()
                if (isResend) {
                    Toast.makeText(appContext, R.string.forgot_resent, Toast.LENGTH_SHORT).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpRequestException) {
                Toast.makeText(appContext, R.string.common_no_internet, Toast.LENGTH_SHORT).show()
            } catch (e: RestException) {
                // чаще всего письма отправляются слишком часто (раз в минуту)
                Log.e("Reset", "Отказ при отправке кода", e)
                Toast.makeText(appContext, R.string.forgot_send_failed, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Log.e("Reset", "Ошибка при отправке кода", e)
                Toast.makeText(appContext, R.string.error_generic, Toast.LENGTH_SHORT).show()
            } finally {
                if (_binding != null) setBusy(false)
            }
        }
    }

    private fun showCodeStep() {
        val b = _binding ?: return
        b.groupStepEmail.isVisible = false
        b.groupStepCode.isVisible = true
        b.tvForgotSent.text = getString(R.string.forgot_code_sent_format, email)
    }

    // Проверяет код и меняет пароль
    private fun confirm() {
        val code = binding.etForgotCode.text.toString().trim()
        val newPassword = binding.etForgotNewPassword.text.toString()
        val repeat = binding.etForgotRepeatPassword.text.toString()

        binding.etForgotCode.error = null
        binding.etForgotNewPassword.error = null
        binding.etForgotRepeatPassword.error = null

        var isValid = true
        if (code.isEmpty()) {
            binding.etForgotCode.error = getString(R.string.error_empty_field)
            isValid = false
        }
        if (newPassword.length < 6) {
            binding.etForgotNewPassword.error = getString(R.string.error_password_short)
            isValid = false
        }
        if (repeat != newPassword) {
            binding.etForgotRepeatPassword.error = getString(R.string.error_password_mismatch)
            isValid = false
        }
        if (!isValid) return

        setBusy(true)
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                try {
                    UserRepository.verifyResetCode(email, code)
                } catch (e: RestException) {
                    _binding?.etForgotCode?.error = getString(R.string.error_code_wrong)
                    return@launch
                }

                try {
                    UserRepository.finishPasswordReset(newPassword)
                } catch (e: RestException) {
                    val same = e.message?.contains("different", ignoreCase = true) == true
                    Toast.makeText(
                        appContext,
                        if (same) R.string.error_password_same_old else R.string.forgot_change_failed,
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                parentFragmentManager.setFragmentResult(RESULT_KEY, bundleOf("email" to email))
                dismiss()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpRequestException) {
                Toast.makeText(appContext, R.string.common_no_internet, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("Reset", "Ошибка при смене пароля", e)
                Toast.makeText(appContext, R.string.error_generic, Toast.LENGTH_SHORT).show()
            } finally {
                if (_binding != null) setBusy(false)
            }
        }
    }

    private fun setBusy(busy: Boolean) {
        val b = _binding ?: return
        isCancelable = !busy
        b.btnCloseForgot.isEnabled = !busy
        b.btnForgotSend.isEnabled = !busy
        b.btnForgotConfirm.isEnabled = !busy
        b.tvForgotResend.isEnabled = !busy
        val alpha = if (busy) 0.5f else 1f
        b.btnForgotSend.alpha = alpha
        b.btnForgotConfirm.alpha = alpha
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val RESULT_KEY = "password_reset_done"
        private const val ARG_EMAIL = "email"

        fun newInstance(email: String) = ForgotPasswordBottomSheet().apply {
            arguments = bundleOf(ARG_EMAIL to email)
        }
    }
}