package ru.ifmo.se.api.application.auth

interface RefreshTokenPolicy {
    val expirationSeconds: Long
}
