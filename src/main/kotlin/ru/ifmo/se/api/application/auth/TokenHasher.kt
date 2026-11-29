package ru.ifmo.se.api.application.auth

interface TokenHasher {
    fun hash(token: String): String
}
