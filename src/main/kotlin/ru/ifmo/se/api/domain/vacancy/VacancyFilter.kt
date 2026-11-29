package ru.ifmo.se.api.domain.vacancy

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.SkillId

data class VacancyFilter(
    val search: String? = null,
    val skillIds: Set<SkillId>? = null,
    val city: String? = null,
    val minSalary: Int? = null,
    val status: VacancyStatus? = null,
    val companyId: CompanyId? = null,
    val teamId: TeamId? = null,
)
