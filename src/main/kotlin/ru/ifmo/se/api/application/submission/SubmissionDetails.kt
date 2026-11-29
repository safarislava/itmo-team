package ru.ifmo.se.api.application.submission

import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.submission.Language
import ru.ifmo.se.api.domain.submission.Submission

data class SubmissionDetails(
    val submission: Submission,
    val sender: Person,
    val language: Language,
)
