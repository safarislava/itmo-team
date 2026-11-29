package ru.ifmo.se.api.presentation.organization

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.organization.Company

@Component
class CompanyResponseMapper {
    fun toResponse(company: Company): CompanyResponse =
        CompanyResponse(
            id = company.id.value,
            name = company.name,
            creationDate = company.creationDate,
        )

    fun toSummaryResponse(company: Company): CompanySummaryResponse =
        CompanySummaryResponse(
            id = company.id.value,
            name = company.name,
            creationDate = company.creationDate,
        )
}
