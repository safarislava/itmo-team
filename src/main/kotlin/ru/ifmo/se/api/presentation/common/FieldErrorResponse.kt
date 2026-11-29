package ru.ifmo.se.api.presentation.common

data class FieldErrorResponse(
    val field: String,
    val message: String,
)
