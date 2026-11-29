package ru.ifmo.se.api.application.vacancy

import ru.ifmo.se.api.domain.organization.Company
import ru.ifmo.se.api.domain.organization.Team
import ru.ifmo.se.api.domain.person.Skill
import ru.ifmo.se.api.domain.vacancy.Vacancy

data class VacancyDetails(
    val vacancy: Vacancy,
    val team: Team,
    val company: Company,
    val skills: List<Skill>,
)
