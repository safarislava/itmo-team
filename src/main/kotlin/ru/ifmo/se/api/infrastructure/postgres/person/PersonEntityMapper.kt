package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonId

@Component
class PersonEntityMapper {
    fun toDomain(entity: PersonEntity): Person =
        Person(
            id = PersonId(entity.id),
            name = entity.name,
            email = entity.email,
            passwordHash = entity.passwordHash,
            role = entity.role,
            companyId = entity.companyId?.let { CompanyId(it) },
            teamId = entity.teamId?.let { TeamId(it) },
            githubUsername = entity.githubUsername,
        )

    fun toEntity(domain: Person): PersonEntity =
        PersonEntity(
            id = domain.id.value,
            name = domain.name,
            email = domain.email,
            passwordHash = domain.passwordHash,
            role = domain.role,
            companyId = domain.companyId?.value,
            teamId = domain.teamId?.value,
            githubUsername = domain.githubUsername,
        )
}
