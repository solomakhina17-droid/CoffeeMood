package com.example.coffeemood

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.ActivityAuthBinding
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.coffeemood.data.MenuRepository
import com.example.coffeemood.data.SupabaseProvider
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import android.widget.Toast

class AuthActivity : AppCompatActivity() {

    private var _binding: ActivityAuthBinding? = null
    private val binding get() = _binding!!

    private var isRegisterMode = false      // false: вход, true: регистрация
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyMode()

        binding.tvAuthSwitch.setOnClickListener {
            isRegisterMode = !isRegisterMode
            applyMode()
        }

        // показать или скрыть пароль
        binding.btnTogglePassword.setOnClickListener { togglePassword() }

        // Главная кнопка и «Готово» на клавиатуре
        binding.btnAuthSubmit.setOnClickListener { submit() }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit()
                true
            } else {
                false
            }
        }

        // Гостевой режим
        binding.tvGuest.setOnClickListener {
            UserRepository.loginAsGuest()
            openMain()
        }

        // Забыли пароль
        binding.tvForgotPassword.setOnClickListener {
            val typed = binding.etEmail.text.toString().trim()
            ForgotPasswordBottomSheet.newInstance(typed).show(supportFragmentManager, "forgot")
        }

        supportFragmentManager.setFragmentResultListener(
            ForgotPasswordBottomSheet.RESULT_KEY,
            this
        ) { _, result ->
            binding.etEmail.setText(result.getString("email").orEmpty())
            binding.etPassword.setText("")
            Toast.makeText(this, R.string.forgot_done, Toast.LENGTH_LONG).show()
        }

        loadMenu()
    }

    // Меняет надписи и показывает или скрывает поля под выбранный режим
    private fun applyMode() {
        binding.tvAuthTitle.setText(
            if (isRegisterMode) R.string.auth_title_register else R.string.auth_title_login
        )
        binding.tvAuthSwitch.setText(
            if (isRegisterMode) R.string.auth_switch_to_login else R.string.auth_switch_to_register
        )
        binding.btnAuthSubmit.setText(
            if (isRegisterMode) R.string.auth_btn_register else R.string.auth_btn_login
        )
        binding.layoutFullName.isVisible = isRegisterMode
        binding.tvForgotPassword.isVisible = !isRegisterMode
        clearErrors()
    }

    private fun clearErrors() {
        binding.tvAuthError.isVisible = false
        binding.etFullName.error = null
        binding.etEmail.error = null
        binding.etPassword.error = null
    }

    private fun togglePassword() {
        isPasswordVisible = !isPasswordVisible
        binding.etPassword.transformationMethod = if (isPasswordVisible) {
            HideReturnsTransformationMethod.getInstance()
        } else {
            PasswordTransformationMethod.getInstance()
        }
        binding.etPassword.setSelection(binding.etPassword.text.length)
        binding.btnTogglePassword.setImageResource(
            if (isPasswordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye
        )
    }

    // Проверяет поля и выполняет вход или регистрацию через Supabase
    private fun submit() {
        if (!MenuRepository.isLoaded) return

        val name = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        clearErrors()
        var isValid = true

        if (isRegisterMode && name.isEmpty()) {
            binding.etFullName.error = getString(R.string.error_empty_field)
            isValid = false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = getString(R.string.error_email_invalid)
            isValid = false
        }
        if (isRegisterMode && password.length < 6) {
            binding.etPassword.error = getString(R.string.error_password_short)
            isValid = false
        } else if (!isRegisterMode && password.isEmpty()) {
            binding.etPassword.error = getString(R.string.error_empty_field)
            isValid = false
        }
        if (!isValid) return

        setBusy(true)
        lifecycleScope.launch {
            try {
                if (isRegisterMode) {
                    UserRepository.register(name, email, password)
                } else {
                    UserRepository.login(email, password)
                }
                openMain()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpRequestException) {
                showAuthError(R.string.common_no_internet)
            } catch (e: RestException) {
                // Сервер ответил отказом
                if (isRegisterMode) {
                    if (e.message?.contains("already", ignoreCase = true) == true) {
                        _binding?.etEmail?.error = getString(R.string.error_email_taken)
                    } else {
                        showAuthError(R.string.error_generic)
                    }
                } else {
                    showAuthError(R.string.auth_error_credentials)
                }
            } catch (e: Exception) {
                Log.e("Auth", "Ошибка входа", e)
                showAuthError(R.string.error_generic)
            } finally {
                if (_binding != null) setBusy(false)
            }
        }
    }

    private fun showAuthError(messageRes: Int) {
        val b = _binding ?: return
        b.tvAuthError.setText(messageRes)
        b.tvAuthError.isVisible = true
    }

    // Пока идёт запрос, кнопки отключены и крутится индикатор
    private fun setBusy(busy: Boolean) {
        binding.progressAuth.isVisible = busy
        setButtonsEnabled(!busy)
    }

    // Загружает меню
    private fun loadMenu() {
        binding.progressAuth.isVisible = true
        binding.tvAuthError.isVisible = false
        binding.tvAuthError.setOnClickListener(null)
        setButtonsEnabled(false)

        lifecycleScope.launch {
            try {
                // Ждём, пока библиотека поднимет сохранённую сессию
                SupabaseProvider.client.auth.awaitInitialization()
                MenuRepository.load()
                ImageLoader.preloadMenu(applicationContext)

                // Был ли вход раньше: тогда экран входа пропускаем
                if (UserRepository.restoreSession()) {
                    openMain()
                    return@launch
                }

                val b = _binding ?: return@launch
                b.progressAuth.isVisible = false
                setButtonsEnabled(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Menu", "Не удалось загрузить данные", e)
                val b = _binding ?: return@launch
                b.progressAuth.isVisible = false
                b.tvAuthError.setText(R.string.menu_load_error)
                b.tvAuthError.isVisible = true
                // Нажатие на сообщение повторяет загрузку
                b.tvAuthError.setOnClickListener { loadMenu() }
            }
        }
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        binding.btnAuthSubmit.isEnabled = enabled
        binding.btnAuthSubmit.alpha = if (enabled) 1f else 0.5f
        binding.tvGuest.isEnabled = enabled
    }

    // Открывает главный экран и закрывает экран входа
    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        // Открывает экран входа и закрывает все остальные экраны
        fun open(context: Context) {
            val intent = Intent(context, AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            context.startActivity(intent)
        }
    }
}