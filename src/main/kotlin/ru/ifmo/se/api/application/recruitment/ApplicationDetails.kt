package ru.ifmo.se.api.application.recruitment

import ru.ifmo.se.api.domain.person.Form
import ru.ifmo.se.api.domain.person.Resume
import ru.ifmo.se.api.domain.recruitment.Application
import ru.ifmo.se.api.domain.recruitment.ApplicationContestResult

data class ApplicationDetails(
    val application: Application,
    val resume: Resume,
    val form: Form,
    val contestResults: List<ApplicationContestResult> = emptyList(),
)
