package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.person.PersonId

interface TeamRepository {
    fun findById(id: TeamId): Team?

    fun findAllById(ids: Iterable<TeamId>): List<Team>

    fun findByTeamleadId(teamleadId: PersonId): Team?

    fun findAll(
        filter: TeamFilter,
        pageQuery: PageQuery,
    ): PageResult<Team>

    fun save(team: Team): Team

    fun delete(id: TeamId)
}
