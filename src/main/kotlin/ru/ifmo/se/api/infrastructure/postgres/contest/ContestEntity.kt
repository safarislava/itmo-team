package ru.ifmo.se.api.infrastructure.postgres.contest

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import ru.ifmo.se.api.infrastructure.postgres.task.TaskEntity
import ru.ifmo.se.api.infrastructure.postgres.vacancy.VacancyEntity
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "contest")
class ContestEntity(
    @Id
    @Column(name = "contest_id")
    override var id: UUID,
    var name: String,
    var scheduledTime: Instant,
    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    var duration: Duration,
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "contest_task",
        joinColumns = [JoinColumn(name = "contest_id")],
        inverseJoinColumns = [JoinColumn(name = "task_id")],
    )
    var tasks: MutableList<TaskEntity> = mutableListOf(),
    @ManyToMany(mappedBy = "contests", fetch = FetchType.LAZY)
    var vacancies: MutableList<VacancyEntity> = mutableListOf(),
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "contest_participant",
        joinColumns = [JoinColumn(name = "contest_id")],
        inverseJoinColumns = [JoinColumn(name = "person_id")],
    )
    var participants: MutableList<PersonEntity> = mutableListOf(),
) : BasicEntity()
