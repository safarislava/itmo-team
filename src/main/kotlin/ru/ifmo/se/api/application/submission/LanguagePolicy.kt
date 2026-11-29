package ru.ifmo.se.api.application.submission

import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRole

@Component
class LanguagePolicy {
    fun checkCanManage(caller: Person) {
        if (caller.role != PersonRole.ADMIN) {
            throw AccessDeniedException("Access is denied. Only an administrator may manage programming languages.")
        }
    }
}
