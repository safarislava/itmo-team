package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId

interface ApplicationResponseRepository {
    fun findById(id: ApplicationResponseId): ApplicationResponse?

    fun findAllByApplicationId(applicationId: ApplicationId): List<ApplicationResponse>

    fun countByApplicationId(applicationId: ApplicationId): Long

    fun findNextApplicationForScreening(
        companyId: CompanyId,
        hrId: PersonId,
    ): ApplicationId?

    fun save(response: ApplicationResponse): ApplicationResponse

    fun delete(response: ApplicationResponse)
}
