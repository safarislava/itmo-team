package ru.ifmo.se.api.application.recruitment

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.organization.TeamNotFoundException
import ru.ifmo.se.api.domain.organization.TeamRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonNotFoundException
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationMaxResponsesReachedException
import ru.ifmo.se.api.domain.recruitment.ApplicationNotFoundException
import ru.ifmo.se.api.domain.recruitment.ApplicationNotInReviewStatusException
import ru.ifmo.se.api.domain.recruitment.ApplicationRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationResponse
import ru.ifmo.se.api.domain.recruitment.ApplicationResponseId
import ru.ifmo.se.api.domain.recruitment.ApplicationResponseNotFoundException
import ru.ifmo.se.api.domain.recruitment.ApplicationResponseRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.api.domain.vacancy.VacancyRepository

@Service
class ApplicationResponseService(
    private val applicationResponseRepository: ApplicationResponseRepository,
    private val applicationRepository: ApplicationRepository,
    private val vacancyRepository: VacancyRepository,
    private val teamRepository: TeamRepository,
    private val personRepository: PersonRepository,
    private val applicationService: ApplicationService,
    private val applicationResponsePolicy: ApplicationResponsePolicy,
    private val reservationService: ApplicationReservationService,
) {
    @WriteDataAccess
    @Transactional
    fun takeNextApplication(currentPerson: Person): ApplicationDetails? {
        val companyId = currentPerson.companyId ?: return null
        val hrId = currentPerson.id

        val nextAppId =
            applicationResponseRepository.findNextApplicationForScreening(
                companyId = companyId,
                hrId = hrId,
            ) ?: return null

        reservationService.reserve(nextAppId, hrId)
        return applicationService.getApplication(currentPerson, nextAppId)
    }

    @ReadOnlyDataAccess
    fun getApplicationResponses(
        currentPerson: Person,
        applicationId: ApplicationId,
    ): List<ApplicationResponseDetails> {
        val application =
            applicationRepository.findById(applicationId)
                ?: throw ApplicationNotFoundException()

        val vacancy =
            vacancyRepository.findById(application.vacancyId)
                ?: throw VacancyNotFoundException()

        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        applicationResponsePolicy.checkCanView(currentPerson, vacancy, team)

        val responses = applicationResponseRepository.findAllByApplicationId(applicationId)
        val hrsById = personRepository.findAllById(responses.map { it.hrId }).associateBy { it.id }
        return responses.map { resp ->
            val hr = hrsById[resp.hrId] ?: throw PersonNotFoundException()
            ApplicationResponseDetails(response = resp, hr = hr)
        }
    }

    @WriteDataAccess
    @Transactional
    fun createApplicationResponse(
        currentPerson: Person,
        applicationId: ApplicationId,
        command: CreateApplicationResponseCommand,
    ): ApplicationResponseDetails {
        val application =
            applicationRepository.findById(applicationId)
                ?: throw ApplicationNotFoundException()

        val vacancy =
            vacancyRepository.findById(application.vacancyId)
                ?: throw VacancyNotFoundException()

        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        applicationResponsePolicy.checkCanCreate(currentPerson, vacancy, team)

        if (application.status != ApplicationStatus.REVIEW) {
            throw ApplicationNotInReviewStatusException()
        }

        val currentCount = applicationResponseRepository.countByApplicationId(applicationId)
        if (currentCount >= 2) {
            throw ApplicationMaxResponsesReachedException()
        }

        val domainResponse =
            ApplicationResponse(
                id = ApplicationResponseId.generate(),
                applicationId = applicationId,
                hrId = currentPerson.id,
                motivation = command.motivation,
                softSkills = command.softSkills,
                petProjects = command.petProjects,
                jobExp = command.jobExp,
                hardSkills = command.hardSkills,
                workFormat = command.workFormat,
            )

        val saved = applicationResponseRepository.save(domainResponse)
        reservationService.release(applicationId)
        return ApplicationResponseDetails(response = saved, hr = currentPerson)
    }

    @WriteDataAccess
    @Transactional
    fun updateApplicationResponse(
        currentPerson: Person,
        applicationId: ApplicationId,
        responseId: ApplicationResponseId,
        command: UpdateApplicationResponseCommand,
    ): ApplicationResponseDetails {
        val existing =
            applicationResponseRepository.findById(responseId)
                ?: throw ApplicationResponseNotFoundException()

        if (existing.applicationId != applicationId) {
            throw ApplicationResponseNotFoundException()
        }

        applicationResponsePolicy.checkCanModify(currentPerson, existing)

        val updated =
            existing.copy(
                motivation = command.motivation,
                softSkills = command.softSkills,
                petProjects = command.petProjects,
                jobExp = command.jobExp,
                hardSkills = command.hardSkills,
                workFormat = command.workFormat,
            )

        val saved = applicationResponseRepository.save(updated)
        val hr = personRepository.findById(saved.hrId) ?: currentPerson
        return ApplicationResponseDetails(response = saved, hr = hr)
    }

    @WriteDataAccess
    @Transactional
    fun deleteApplicationResponse(
        currentPerson: Person,
        applicationId: ApplicationId,
        responseId: ApplicationResponseId,
    ) {
        val existing =
            applicationResponseRepository.findById(responseId)
                ?: throw ApplicationResponseNotFoundException()

        if (existing.applicationId != applicationId) {
            throw ApplicationResponseNotFoundException()
        }

        applicationResponsePolicy.checkCanModify(currentPerson, existing)

        applicationResponseRepository.delete(existing)
    }
}
