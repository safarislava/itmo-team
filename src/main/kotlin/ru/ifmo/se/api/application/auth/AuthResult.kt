package ru.ifmo.se.api.application.auth

import ru.ifmo.se.api.domain.person.Person

data class AuthResult(
    val accessToken: String,
    val refreshToken: String,
    val person: Person,
)
