package ru.ifmo.se.api.infrastructure.postgres.analytics

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import ru.ifmo.se.api.infrastructure.postgres.person.PersonEntity
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "coder_report")
class CoderReportEntity(
    @Id
    @Column(name = "report_id")
    override var id: UUID,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coder_id")
    var coder: PersonEntity?,
    var countOpenedPr: Int,
    var countClosedPr: Int,
    var countReviewedPr: Int,
    var countCommits: Int,
    var reportDate: LocalDate,
) : BasicEntity()
