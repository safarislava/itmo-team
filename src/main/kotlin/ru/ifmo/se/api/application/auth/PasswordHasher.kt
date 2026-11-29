package ru.ifmo.se.api.application.auth

interface PasswordHasher {
    fun hash(rawPassword: String): String

    fun matches(
        rawPassword: String,
        hashedPassword: String,
    ): Boolean
}
