package ru.ifmo.se.api.domain.person

data class Skill(
    val id: SkillId,
    val name: String,
    val description: String?,
)
