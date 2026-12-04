package ru.ifmo.se.api.domain.person

interface ResumeRepository {
    fun findById(id: ResumeId): Resume?

    fun save(resume: Resume): Resume

    fun delete(resume: Resume)

    fun findExistingS3Keys(keys: Collection<String>): Set<String>
}
