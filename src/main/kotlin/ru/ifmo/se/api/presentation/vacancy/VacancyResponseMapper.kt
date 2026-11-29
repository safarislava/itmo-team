package ru.ifmo.se.api.presentation.vacancy

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.vacancy.VacancyDetails
import ru.ifmo.se.api.application.vacancy.VacancyStatusResultDto
import ru.ifmo.se.api.domain.vacancy.VacancySummary
import ru.ifmo.se.api.presentation.organization.CompanyResponse
import ru.ifmo.se.api.presentation.organization.TeamSummaryResponse
import ru.ifmo.se.api.presentation.person.SkillResponse

@Component
class VacancyResponseMapper {
    fun toSummaryResponse(summary: VacancySummary): VacancyListItemResponse =
        VacancyListItemResponse(
            id = summary.id.value,
            title = summary.title,
            city = summary.city,
            salary = summary.salary,
            status = summary.status,
            createdAt = summary.createdAt,
            companyId = summary.companyId.value,
            companyName = summary.companyName,
        )

    fun toResponse(details: VacancyDetails): VacancyResponse =
        VacancyResponse(
            id = details.vacancy.id.value,
            title = details.vacancy.title,
            description = details.vacancy.description,
            team =
                TeamSummaryResponse(
                    id = details.team.id.value,
                    name = details.team.name,
                ),
            company =
                CompanyResponse(
                    id = details.company.id.value,
                    name = details.company.name,
                    creationDate = details.company.creationDate,
                ),
            city = details.vacancy.city,
            status = details.vacancy.status,
            salary = details.vacancy.salary,
            skills =
                details.skills.map {
                    SkillResponse(
                        id = it.id.value,
                        name = it.name,
                        description = it.description,
                    )
                },
            createdAt = details.vacancy.createdAt,
            closedAt = details.vacancy.closedAt,
        )

    fun toStatusResponse(result: VacancyStatusResultDto): VacancyStatusResponse =
        VacancyStatusResponse(
            vacancy = toResponse(result.details),
            rejectedApplicationIds = result.rejectedApplicationIds.map { it.value },
        )
}
