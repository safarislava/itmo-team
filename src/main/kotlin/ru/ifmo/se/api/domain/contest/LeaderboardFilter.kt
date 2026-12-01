package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.person.SkillId
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyId

data class LeaderboardFilter(
    val vacancyId: VacancyId,
    val motivationWeight: Double = 1.0,
    val softSkillsWeight: Double = 1.0,
    val petProjectsWeight: Double = 1.0,
    val jobExpWeight: Double = 1.0,
    val hardSkillsWeight: Double = 1.0,
    val workFormatWeight: Double = 1.0,
    val contestWeight: Double = 1.0,
    val aiWeight: Double = 1.0,
    val minScore: Double? = null,
    val status: ApplicationStatus? = null,
    val skillIds: Set<SkillId>? = null,
)
