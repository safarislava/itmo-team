package ru.ifmo.se.api.domain.recruitment

data class ApplicationScore(
    val applicationId: ApplicationId,
    val motivation: Short,
    val softSkills: Short,
    val petProjects: Short,
    val jobExp: Short,
    val hardSkills: Short,
    val workFormat: Short,
)
