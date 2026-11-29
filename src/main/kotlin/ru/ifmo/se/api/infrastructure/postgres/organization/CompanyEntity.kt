package ru.ifmo.se.api.infrastructure.postgres.organization

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "company")
class CompanyEntity(
    @Id
    @Column(name = "company_id")
    override var id: UUID,
    var name: String,
    var creationDate: LocalDate,
    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY)
    var teams: MutableList<TeamEntity> = mutableListOf(),
) : BasicEntity()
