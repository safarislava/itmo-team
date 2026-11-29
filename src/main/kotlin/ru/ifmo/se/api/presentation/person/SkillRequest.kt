package ru.ifmo.se.api.presentation.person

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SkillRequest(
    @field:NotBlank
    @field:Size(min = 1, max = 255)
    val name: String,
    val description: String? = null,
)
