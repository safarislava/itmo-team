package ru.ifmo.se.api.domain.person

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId

interface PersonRepository {
    fun findById(id: PersonId): Person?

    fun findAllById(ids: Iterable<PersonId>): List<Person>

    fun save(person: Person): Person

    fun delete(person: Person)

    fun deleteById(id: PersonId): Boolean

    fun findByEmail(email: String): Person?

    fun findAllByTeamId(teamId: TeamId): List<Person>

    fun findAllByCompanyId(companyId: CompanyId): List<Person>

    fun findAllByRole(role: PersonRole): List<Person>

    fun findByFilter(
        filter: PersonFilter,
        page: PageQuery,
    ): PageResult<Person>
}
