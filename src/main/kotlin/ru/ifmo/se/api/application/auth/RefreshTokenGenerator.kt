package ru.ifmo.se.api.application.auth

interface RefreshTokenGenerator {
    fun generate(): String
}
