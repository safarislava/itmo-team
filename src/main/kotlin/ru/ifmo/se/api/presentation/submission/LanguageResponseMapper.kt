package ru.ifmo.se.api.presentation.submission

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.submission.Language

@Component
class LanguageResponseMapper {
    fun toResponse(domain: Language): LanguageResponse =
        LanguageResponse(
            id = domain.id.value,
            name = domain.name,
            version = domain.version,
            sourceFilename = domain.sourceFilename,
            compileCommand = domain.compileCommand,
            runCommand = domain.runCommand,
        )
}
