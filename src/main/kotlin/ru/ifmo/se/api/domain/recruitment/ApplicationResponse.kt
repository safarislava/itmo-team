package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.person.PersonId

data class ApplicationResponse(
    val id: ApplicationResponseId,
    val applicationId: ApplicationId,
    val hrId: PersonId,
    val motivation: Short,
    val softSkills: Short,
    val petProjects: Short,
    val jobExp: Short,
    val hardSkills: Short,
    val workFormat: Short,
)
