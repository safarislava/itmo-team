package ru.ifmo.se.api.infrastructure.postgres.task

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import java.util.UUID

@Entity
@Table(name = "task")
class TaskEntity(
    @Id
    @Column(name = "task_id")
    override var id: UUID,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    var author: PersonEntity,
    var name: String,
    var description: String?,
    var timeLimit: Int,
    var memoryLimit: Int,
) : BasicEntity()
