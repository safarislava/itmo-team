package ru.ifmo.se.api.infrastructure.postgres.interview

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import ru.ifmo.se.api.domain.interview.InterviewStatus
import ru.ifmo.se.api.domain.interview.RecordingStatus
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import ru.ifmo.se.api.infrastructure.postgres.vacancy.VacancyEntity
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "interview")
class InterviewEntity(
    @Id
    @Column(name = "interview_id")
    override var id: UUID,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    var candidate: PersonEntity,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teamlead_id")
    var teamlead: PersonEntity,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vacancy_id")
    var vacancy: VacancyEntity,
    @Column(name = "video_s3key", insertable = false, updatable = false)
    var videoS3key: String?,
    var scheduledStart: Instant,
    var scheduledEnd: Instant,
    @Enumerated(EnumType.STRING)
    var status: InterviewStatus,
    @Column(insertable = false, updatable = false)
    var extendedMinutes: Short = 0,
    @Column(insertable = false, updatable = false)
    var languageId: UUID? = null,
    @Column(insertable = false, updatable = false)
    var startedAt: Instant? = null,
    @Column(insertable = false, updatable = false)
    var endedAt: Instant? = null,
    @Enumerated(EnumType.STRING)
    @Column(insertable = false, updatable = false)
    var recordingStatus: RecordingStatus = RecordingStatus.NONE,
) : BasicEntity()
