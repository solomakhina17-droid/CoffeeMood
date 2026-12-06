package com.example.coffeemood.data

// Данные текущего пользователя
object UserRepository {

    var name: String = "Евгения"
        private set

    var email: String = "user@example.com"
        private set

    // Тестовый пароль для проверки смены пароля
    private var password: String = "123456"

    fun update(newName: String, newEmail: String) {
        name = newName
        email = newEmail
    }

    // Совпадает ли введённый пароль с текущим
    fun checkPassword(input: String): Boolean = input == password

    fun changePassword(newPassword: String) {
        password = newPassword
    }
}