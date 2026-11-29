package ru.ifmo.se.api.application.person

import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.domain.person.Resume

@Component
class ResumePolicy {
    fun checkCanAccess(
        caller: Person,
        resume: Resume,
    ) {
        if (caller.role == PersonRole.ADMIN) {
            return
        }
        if (resume.candidateId == caller.id) {
            return
        }
        throw AccessDeniedException("Access is denied. Only the owner or admin can access this resume.")
    }

    fun checkCanUpdate(
        caller: Person,
        resume: Resume,
    ) {
        if (caller.role == PersonRole.ADMIN) {
            return
        }
        if (resume.candidateId == caller.id) {
            return
        }
        throw AccessDeniedException("Access is denied. Only the owner or admin can update this resume.")
    }
}
