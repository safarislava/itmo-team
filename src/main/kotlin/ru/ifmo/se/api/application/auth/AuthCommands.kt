package ru.ifmo.se.api.application.auth

data class RegisterCommand(
    val name: String,
    val email: String,
    val password: String,
)

data class LoginCommand(
    val email: String,
    val password: String,
)
