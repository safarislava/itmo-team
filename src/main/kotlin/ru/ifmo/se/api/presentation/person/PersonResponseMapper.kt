package ru.ifmo.se.api.presentation.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.organization.CompanyRepository
import ru.ifmo.se.api.domain.organization.TeamRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.presentation.organization.CompanyResponseMapper
import ru.ifmo.se.api.presentation.organization.TeamResponseMapper

@Component
class PersonResponseMapper(
    private val companyRepository: CompanyRepository,
    private val teamRepository: TeamRepository,
    private val companyResponseMapper: CompanyResponseMapper,
    private val teamResponseMapper: TeamResponseMapper,
) {
    fun toResponse(person: Person): PersonResponse {
        val company =
            person.companyId
                ?.let { companyRepository.findById(it) }
                ?.let(companyResponseMapper::toSummaryResponse)

        val team =
            person.teamId
                ?.let { teamRepository.findById(it) }
                ?.let(teamResponseMapper::toSummaryResponse)

        return PersonResponse(
            id = person.id.value,
            name = person.name,
            email = person.email,
            role = person.role,
            company = company,
            team = team,
            githubUsername = person.githubUsername,
        )
    }

    fun toSummaryResponse(person: Person): ru.ifmo.se.api.presentation.person.PersonSummaryResponse =
        PersonSummaryResponse(
            id = person.id.value,
            name = person.name,
            role = person.role,
        )
}
