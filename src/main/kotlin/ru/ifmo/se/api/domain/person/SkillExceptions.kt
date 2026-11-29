package ru.ifmo.se.api.domain.person

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class SkillNotFoundException(
    message: String = "Skill not found.",
) : DomainNotFoundException(message)

class SkillBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)
