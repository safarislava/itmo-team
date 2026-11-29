package ru.ifmo.se.api.application.person

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.PersonRole

data class CreatePersonCommand(
    val name: String,
    val email: String,
    val role: PersonRole,
    val companyId: CompanyId?,
    val teamId: TeamId?,
)

data class UpdatePersonCommand(
    val role: PersonRole,
    val companyId: CompanyId? = null,
    val teamId: TeamId?,
)

data class UpdateProfileCommand(
    val name: String,
    val email: String,
    val githubUsername: String?,
)

data class ChangePasswordCommand(
    val currentPassword: String,
    val newPassword: String,
)
