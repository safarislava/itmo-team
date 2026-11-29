package ru.ifmo.se.api.presentation.task

data class TestRequest(
    val input: String,
    val output: String,
    val hidden: Boolean = true,
)
