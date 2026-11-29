package ru.ifmo.se.api.infrastructure.postgres.submission

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import ru.ifmo.se.api.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Table(name = "language")
class LanguageEntity(
    @Id
    @Column(name = "language_id")
    override var id: UUID,
    var name: String,
    var version: String,
    var sourceFilename: String,
    var compileCommand: String?,
    var runCommand: String,
) : BasicEntity()
