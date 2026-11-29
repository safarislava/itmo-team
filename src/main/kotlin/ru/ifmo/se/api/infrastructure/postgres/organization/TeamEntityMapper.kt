package ru.ifmo.se.api.infrastructure.postgres.organization

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.Team
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.infrastructure.postgres.person.JpaPersonRepository

@Component
class TeamEntityMapper(
    private val companyRepository: JpaCompanyRepository,
    private val personRepository: JpaPersonRepository,
) {
    fun toDomain(entity: TeamEntity): Team =
        Team(
            id = TeamId(entity.id),
            name = entity.name,
            companyId = CompanyId(entity.company.id),
            teamleadId = PersonId(entity.teamlead.id),
        )

    fun toEntity(domain: Team): TeamEntity =
        TeamEntity(
            id = domain.id.value,
            name = domain.name,
            company = companyRepository.getReferenceById(domain.companyId.value),
            teamlead = personRepository.getReferenceById(domain.teamleadId.value),
        )
}
