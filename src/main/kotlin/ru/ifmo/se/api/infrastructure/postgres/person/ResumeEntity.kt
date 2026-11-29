package ru.ifmo.se.api.infrastructure.postgres.person

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Table(name = "resume")
class ResumeEntity(
    @Id
    @Column(name = "resume_id")
    override var id: UUID,
    @Column(name = "candidate_id")
    var candidateId: UUID,
    var s3key: String,
    var filename: String,
) : BasicEntity()
