package ru.ifmo.se.api.application.analytics

import ru.ifmo.se.api.domain.person.PersonId
import java.time.LocalDate

data class CoderReportTask(
    val coderId: PersonId,
    val date: LocalDate,
)

interface CoderReportTaskQueue {
    fun enqueue(task: CoderReportTask)

    fun enqueueAll(tasks: Collection<CoderReportTask>): Int
}
