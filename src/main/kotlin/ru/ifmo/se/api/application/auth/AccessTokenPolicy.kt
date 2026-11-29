package ru.ifmo.se.api.application.auth

interface AccessTokenPolicy {
    val expirationSeconds: Long
}
