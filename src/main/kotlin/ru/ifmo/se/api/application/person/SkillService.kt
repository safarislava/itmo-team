package ru.ifmo.se.api.application.person

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.Skill
import ru.ifmo.se.api.domain.person.SkillId
import ru.ifmo.se.api.domain.person.SkillNotFoundException
import ru.ifmo.se.api.domain.person.SkillRepository

@Service
class SkillService(
    private val skillRepository: SkillRepository,
    private val skillPolicy: SkillPolicy,
) {
    @ReadOnlyDataAccess
    fun listSkills(search: String?): List<Skill> = skillRepository.findAll(search)

    @ReadOnlyDataAccess
    fun getSkill(id: SkillId): Skill = skillRepository.findById(id) ?: throw SkillNotFoundException()

    @WriteDataAccess
    @Transactional
    fun createSkill(
        caller: Person,
        command: SkillCommand,
    ): Skill {
        skillPolicy.checkCanManage(caller)
        val skill =
            Skill(
                id = SkillId.generate(),
                name = command.name.trim(),
                description = command.description?.trim()?.takeIf { it.isNotEmpty() },
            )
        return skillRepository.save(skill)
    }

    @WriteDataAccess
    @Transactional
    fun updateSkill(
        caller: Person,
        id: SkillId,
        command: SkillCommand,
    ): Skill {
        skillPolicy.checkCanManage(caller)
        val existing = skillRepository.findById(id) ?: throw SkillNotFoundException()
        val updated =
            existing.copy(
                name = command.name.trim(),
                description = command.description?.trim()?.takeIf { it.isNotEmpty() },
            )
        return skillRepository.save(updated)
    }

    @WriteDataAccess
    @Transactional
    fun deleteSkill(
        caller: Person,
        id: SkillId,
    ) {
        skillPolicy.checkCanManage(caller)
        skillRepository.findById(id) ?: throw SkillNotFoundException()
        skillRepository.delete(id)
    }
}
