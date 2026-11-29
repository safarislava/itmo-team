package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.common.DomainConflictException

class InvalidTeamMemberException(
    message: String = "The person is a candidate, belongs to another company or leads another team.",
) : DomainConflictException(message)

class TeamLeadCannotBeRemovedException(
    message: String = "The person is the team lead of the team.",
) : DomainConflictException(message)
