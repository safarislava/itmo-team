package ru.ifmo.se.api.application.interview

import ru.ifmo.se.api.domain.interview.Interview
import ru.ifmo.se.api.domain.interview.InterviewFeedback
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.vacancy.Vacancy

data class InterviewDetails(
    val interview: Interview,
    val applicationId: ApplicationId,
    val candidate: Person,
    val teamlead: Person,
    val vacancy: Vacancy,
    val feedback: InterviewFeedback? = null,
)
