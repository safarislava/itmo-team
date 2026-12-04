package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.person.Resume
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.person.ResumeRepository

@Repository
class ResumeRepositoryImpl(
    private val repo: JpaResumeRepository,
    private val mapper: ResumeEntityMapper,
) : ResumeRepository {
    override fun findById(id: ResumeId): Resume? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun save(resume: Resume): Resume = mapper.toDomain(repo.save(mapper.toEntity(resume)))

    override fun delete(resume: Resume) = repo.deleteById(resume.id.value)

    override fun findExistingS3Keys(keys: Collection<String>): Set<String> =
        if (keys.isEmpty()) emptySet() else repo.findExistingS3Keys(keys)
}
