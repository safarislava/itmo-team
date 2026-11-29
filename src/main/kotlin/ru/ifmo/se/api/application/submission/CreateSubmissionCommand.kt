package ru.ifmo.se.api.application.submission

import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.submission.LanguageId
import ru.ifmo.se.api.domain.task.TaskId

data class CreateSubmissionCommand(
    val contestId: ContestId,
    val taskId: TaskId,
    val languageId: LanguageId,
    val sourceCode: String,
)
