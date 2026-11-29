package ru.ifmo.se.api.infrastructure.postgres.submission

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToOne
import jakarta.persistence.PrimaryKeyJoinColumn
import jakarta.persistence.Table
import ru.ifmo.se.api.domain.submission.SubmissionStatus
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import ru.ifmo.se.api.infrastructure.postgres.contest.ContestEntity
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import ru.ifmo.se.api.infrastructure.postgres.task.TaskEntity
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "submission")
class SubmissionEntity(
    @Id
    @Column(name = "submission_id")
    override var id: UUID,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    var sender: PersonEntity,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id")
    var contest: ContestEntity,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    var task: TaskEntity,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id")
    var language: LanguageEntity,
    @Column(name = "snapshot_s3key")
    var snapshotS3key: String,
    @Enumerated(EnumType.STRING)
    var status: SubmissionStatus,
    var attempt: Short,
    var aiScore: Short?,
    var submittedAt: Instant,
    @Column(name = "lease_token")
    var leaseToken: UUID?,
    @Column(name = "lease_until")
    var leaseUntil: Instant?,
    @Column(name = "retry_count")
    var retryCount: Short,
    @OneToOne(fetch = FetchType.LAZY)
    @PrimaryKeyJoinColumn
    var response: SubmissionResponseEntity?,
) : BasicEntity()
