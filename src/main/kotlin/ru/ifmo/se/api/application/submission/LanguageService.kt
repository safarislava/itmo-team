package ru.ifmo.se.api.application.submission

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.submission.Language
import ru.ifmo.se.api.domain.submission.LanguageId
import ru.ifmo.se.api.domain.submission.LanguageNotFoundException
import ru.ifmo.se.api.domain.submission.LanguageRepository

@Service
class LanguageService(
    private val languageRepository: LanguageRepository,
    private val languagePolicy: LanguagePolicy,
) {
    @ReadOnlyDataAccess
    fun listLanguages(): List<Language> = languageRepository.findAll()

    @ReadOnlyDataAccess
    fun getLanguage(id: LanguageId): Language = languageRepository.findById(id) ?: throw LanguageNotFoundException()

    @WriteDataAccess
    @Transactional
    fun createLanguage(
        caller: Person,
        command: LanguageCommand,
    ): Language {
        languagePolicy.checkCanManage(caller)
        val language =
            Language(
                id = LanguageId.generate(),
                name = command.name.trim(),
                version = command.version.trim(),
                sourceFilename = command.sourceFilename.trim(),
                compileCommand = command.compileCommand?.trim()?.takeIf { it.isNotBlank() },
                runCommand = command.runCommand.trim(),
            )
        return languageRepository.save(language)
    }

    @WriteDataAccess
    @Transactional
    fun updateLanguage(
        caller: Person,
        id: LanguageId,
        command: LanguageCommand,
    ): Language {
        languagePolicy.checkCanManage(caller)
        val existing = languageRepository.findById(id) ?: throw LanguageNotFoundException()
        val updated =
            existing.copy(
                name = command.name.trim(),
                version = command.version.trim(),
                sourceFilename = command.sourceFilename.trim(),
                compileCommand = command.compileCommand?.trim()?.takeIf { it.isNotBlank() },
                runCommand = command.runCommand.trim(),
            )
        return languageRepository.save(updated)
    }

    @WriteDataAccess
    @Transactional
    fun deleteLanguage(
        caller: Person,
        id: LanguageId,
    ) {
        languagePolicy.checkCanManage(caller)
        languageRepository.findById(id) ?: throw LanguageNotFoundException()
        languageRepository.delete(id)
    }
}
