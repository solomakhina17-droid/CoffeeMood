package com.example.coffeemood.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.auth.OtpType
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// Пользователь приложения
object UserRepository {
    enum class RegisterResult { LOGGED_IN, NEEDS_CONFIRMATION }

    class EmailTakenException : Exception()

    private val auth get() = SupabaseProvider.client.auth
    private val db get() = SupabaseProvider.client

    private var currentId: String? = null
    private var currentName: String = ""
    private var currentEmail: String = ""

    // Вошёл как гость
    var isGuest: Boolean = false
        private set

    val isLoggedIn: Boolean get() = currentId != null

    // Номер пользователя в Supabase (uuid)
    val currentUserId: String? get() = currentId

    val name: String get() = currentName

    val email: String get() = currentEmail

    // Вход
    suspend fun login(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        loadCurrentUser()
    }

    // Регистрация
    suspend fun register(name: String, email: String, password: String): RegisterResult {
        val user = auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject { put("full_name", name) }
        }

        if (user != null && user.identities.isNullOrEmpty()) throw EmailTakenException()

        if (auth.currentSessionOrNull() != null) {
            loadCurrentUser()
            return RegisterResult.LOGGED_IN
        }
        return RegisterResult.NEEDS_CONFIRMATION
    }

    // Проверка кода из письма
    suspend fun confirmEmail(email: String, code: String) {
        auth.verifyEmailOtp(type = OtpType.Email.SIGNUP, email = email, token = code)
        loadCurrentUser()
    }

    // Отправить код ещё раз
    suspend fun resendConfirmation(email: String) {
        auth.resendEmail(OtpType.Email.SIGNUP, email)
    }

    fun loginAsGuest() {
        clearLocal()
        isGuest = true
    }

    // Выход
    suspend fun logout() {
        if (isLoggedIn) {
            try {
                auth.signOut()
            } catch (e: Exception) {
            }
        }
        clearLocal()
    }

    // Восстанавливает вход, сохранённый с прошлого запуска.
    suspend fun restoreSession(): Boolean {
        if (auth.currentSessionOrNull() == null) return false
        return try {
            loadCurrentUser()
            isLoggedIn
        } catch (e: RestException) {
            // Сессия недействительна (например, пользователя удалили): сбрасываем
            try {
                auth.signOut()
            } catch (ignored: Exception) {
            }
            clearLocal()
            false
        }
    }

    // Меняет имя в профиле
    suspend fun updateName(newName: String) {
        val id = currentId ?: return
        db.from("profiles").update({ set("full_name", newName) }) {
            filter { eq("id", id) }
        }
        currentName = newName
    }

    // Проверка старого пароля
    suspend fun verifyPassword(input: String): Boolean {
        return try {
            auth.signInWith(Email) {
                this.email = currentEmail
                this.password = input
            }
            true
        } catch (e: RestException) {
            false
        }
    }

    suspend fun changePassword(newPassword: String) {
        auth.updateUser { password = newPassword }
    }

    suspend fun sendResetCode(email: String) {
        auth.resetPasswordForEmail(email)
    }

    suspend fun verifyResetCode(email: String, code: String) {
        auth.verifyEmailOtp(type = OtpType.Email.RECOVERY, email = email, token = code)
    }

    suspend fun finishPasswordReset(newPassword: String) {
        try {
            auth.updateUser { password = newPassword }
        } finally {
            try {
                auth.signOut()
            } catch (e: Exception) {
            }
            clearLocal()
        }
    }

    // Загружает данные вошедшего пользователя
    private suspend fun loadCurrentUser() {
        val user = auth.currentUserOrNull() ?: return
        val profile = db.from("profiles").select {
            filter { eq("id", user.id) }
        }.decodeSingleOrNull<ProfileDto>()

        currentId = user.id
        currentEmail = user.email ?: ""
        // Если имя не задано, показываем часть почты до @
        currentName = profile?.fullName?.takeIf { it.isNotBlank() }
            ?: currentEmail.substringBefore("@")
        isGuest = false
    }

    private fun clearLocal() {
        currentId = null
        currentName = ""
        currentEmail = ""
        isGuest = false
        OrderRepository.clearLocal()
    }
}