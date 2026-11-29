package ru.ifmo.se.api.domain.person

interface SkillRepository {
    fun findById(id: SkillId): Skill?

    fun findAllById(ids: Iterable<SkillId>): List<Skill>

    fun findAll(search: String? = null): List<Skill>

    fun save(skill: Skill): Skill

    fun delete(id: SkillId)
}
