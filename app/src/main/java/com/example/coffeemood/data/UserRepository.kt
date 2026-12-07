package com.example.coffeemood.data

// Пользователи приложения
object UserRepository {

    private class Account(
        val id: Int,
        var name: String,
        var email: String,
        var password: String
    )

    // Тестовый пользователь: user@example.com / 123456
    private val accounts = mutableListOf(
        Account(1, "Евгения", "user@example.com", "123456")
    )
    private var nextId = 2

    // Кто сейчас вошёл (null, если никто или гость)
    private var current: Account? = null

    // Вошёл как гость
    var isGuest: Boolean = false
        private set

    val isLoggedIn: Boolean get() = current != null

    val currentUserId: Int? get() = current?.id

    val name: String get() = current?.name ?: ""

    val email: String get() = current?.email ?: ""

    // Вход
    fun login(email: String, password: String): Boolean {
        val account = accounts.find {
            it.email.equals(email, ignoreCase = true) && it.password == password
        } ?: return false
        current = account
        isGuest = false
        return true
    }

    // Регистрация
    fun register(name: String, email: String, password: String): Boolean {
        if (accounts.any { it.email.equals(email, ignoreCase = true) }) return false
        val account = Account(nextId++, name, email, password)
        accounts.add(account)
        current = account
        isGuest = false
        return true
    }

    fun loginAsGuest() {
        current = null
        isGuest = true
    }

    fun logout() {
        current = null
        isGuest = false
    }

    // Занята ли почта другим пользователем
    fun isEmailTakenByOther(email: String): Boolean =
        accounts.any { it.id != current?.id && it.email.equals(email, ignoreCase = true) }

    fun update(newName: String, newEmail: String) {
        current?.let {
            it.name = newName
            it.email = newEmail
        }
    }

    // Совпадает ли введённый пароль с текущим
    fun checkPassword(input: String): Boolean = current?.password == input

    fun changePassword(newPassword: String) {
        current?.password = newPassword
    }
}