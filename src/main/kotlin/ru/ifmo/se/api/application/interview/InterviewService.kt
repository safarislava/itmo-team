package ru.ifmo.se.api.application.interview

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.EmailService
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.common.map
import ru.ifmo.se.api.domain.interview.Interview
import ru.ifmo.se.api.domain.interview.InterviewBadRequestException
import ru.ifmo.se.api.domain.interview.InterviewFeedbackRepository
import ru.ifmo.se.api.domain.interview.InterviewFilter
import ru.ifmo.se.api.domain.interview.InterviewId
import ru.ifmo.se.api.domain.interview.InterviewNotFoundException
import ru.ifmo.se.api.domain.interview.InterviewRecordingNotFoundException
import ru.ifmo.se.api.domain.interview.InterviewRepository
import ru.ifmo.se.api.domain.interview.InterviewStatus
import ru.ifmo.se.api.domain.organization.TeamNotFoundException
import ru.ifmo.se.api.domain.organization.TeamRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonNotFoundException
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationNotFoundException
import ru.ifmo.se.api.domain.recruitment.ApplicationRepository
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.api.domain.vacancy.VacancyRepository
import java.time.Instant

@Service
class InterviewService(
    private val interviewRepository: InterviewRepository,
    private val interviewFeedbackRepository: InterviewFeedbackRepository,
    private val applicationRepository: ApplicationRepository,
    private val vacancyRepository: VacancyRepository,
    private val teamRepository: TeamRepository,
    private val personRepository: PersonRepository,
    private val interviewPolicy: InterviewPolicy,
    private val emailService: EmailService,
    private val liveCodingSessionProvider: LiveCodingSessionProvider,
    private val interviewRecordingStorage: InterviewRecordingStorage,
) {
    @WriteDataAccess
    @Transactional
    fun scheduleInterview(
        currentPerson: Person,
        command: ScheduleInterviewCommand,
    ): InterviewDetails {
        val application =
            applicationRepository.findById(command.applicationId)
                ?: throw ApplicationNotFoundException()

        val vacancy =
            vacancyRepository.findById(application.vacancyId)
                ?: throw VacancyNotFoundException()

        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        interviewPolicy.checkCanSchedule(currentPerson, vacancy, team)

        if (!command.scheduledStart.isAfter(Instant.now())) {
            throw InterviewBadRequestException("scheduledStart must be in the future.")
        }
        if (!command.scheduledEnd.isAfter(command.scheduledStart)) {
            throw InterviewBadRequestException("scheduledEnd must be later than scheduledStart.")
        }

        if (application.status == ApplicationStatus.NEW ||
            application.status == ApplicationStatus.REJECTED ||
            application.status == ApplicationStatus.OFFER
        ) {
            throw InterviewBadRequestException("The application has not passed the screening or is already finalized.")
        }

        interviewRepository.scheduleInterview(
            applicationId = command.applicationId,
            scheduledStart = command.scheduledStart,
            scheduledEnd = command.scheduledEnd,
        )

        val interview =
            interviewRepository.findLatestScheduled(
                candidateId = application.candidateId,
                vacancyId = application.vacancyId,
                scheduledStart = command.scheduledStart,
            ) ?: throw InterviewNotFoundException("Failed to retrieve the scheduled interview.")

        val candidate =
            personRepository.findById(application.candidateId)
                ?: throw PersonNotFoundException()

        emailService.sendInterviewInvitation(
            toEmail = candidate.email,
            interviewId = interview.id.value,
            scheduledStart = interview.scheduledStart,
        )

        val teamlead =
            personRepository.findById(interview.teamleadId)
                ?: currentPerson

        return InterviewDetails(
            interview = interview,
            applicationId = application.id,
            candidate = candidate,
            teamlead = teamlead,
            vacancy = vacancy,
            feedback = null,
        )
    }

    @ReadOnlyDataAccess
    fun getInterviews(
        currentPerson: Person,
        pageQuery: PageQuery,
        filter: InterviewFilter,
    ): PageResult<InterviewDetails> {
        val scopedFilter =
            interviewPolicy.applyFilterScope(currentPerson, filter)
                ?: return PageResult.empty(pageQuery.pageNumber)

        val paged = interviewRepository.findAll(scopedFilter, pageQuery)
        return paged.map { interview -> assembleDetails(currentPerson, interview) }
    }

    @ReadOnlyDataAccess
    fun getInterview(
        currentPerson: Person,
        interviewId: InterviewId,
    ): InterviewDetails {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()

        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        interviewPolicy.checkCanView(currentPerson, interview, vacancy, team)
        return assembleDetails(currentPerson, interview)
    }

    @ReadOnlyDataAccess
    fun joinInterview(
        currentPerson: Person,
        interviewId: InterviewId,
    ): LiveCodingSessionCredentials {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        interviewPolicy.checkCanJoin(currentPerson, interview)

        if (interview.status != InterviewStatus.SCHEDULED) {
            throw InterviewBadRequestException("The interview is not scheduled. Scheduled start: ${interview.scheduledStart}")
        }

        val now = Instant.now()
        if (now.isBefore(interview.scheduledStart) || now.isAfter(interview.scheduledEnd)) {
            throw InterviewBadRequestException(
                "The current time is outside the scheduled window. Scheduled start: ${interview.scheduledStart}",
            )
        }

        return liveCodingSessionProvider.createSession(interviewId, interview.scheduledEnd)
    }

    @WriteDataAccess
    @Transactional
    fun updateInterviewStatus(
        currentPerson: Person,
        interviewId: InterviewId,
        command: UpdateInterviewStatusCommand,
    ): InterviewDetails {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        interviewPolicy.checkCanUpdateStatus(currentPerson, interview)

        if (interview.status != InterviewStatus.SCHEDULED) {
            throw InterviewBadRequestException("The interview is not scheduled.")
        }

        if (command.status !in setOf(InterviewStatus.COMPLETED, InterviewStatus.CANCELLED)) {
            throw InterviewBadRequestException("Status must be COMPLETED or CANCELLED.")
        }

        val updatedInterview =
            interview.copy(
                status = command.status,
                videoS3key =
                    if (command.status == InterviewStatus.COMPLETED && interview.videoS3key == null) {
                        "interviews/${interview.id.value}/recording.mp4"
                    } else {
                        interview.videoS3key
                    },
            )

        val saved = interviewRepository.save(updatedInterview)
        return assembleDetails(currentPerson, saved)
    }

    @ReadOnlyDataAccess
    fun getInterviewRecordingUrl(
        currentPerson: Person,
        interviewId: InterviewId,
    ): String {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()

        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        interviewPolicy.checkCanViewRecording(currentPerson, interview, vacancy, team)

        val s3key = interview.videoS3key ?: throw InterviewRecordingNotFoundException()
        return interviewRecordingStorage.getPresignedUrl(s3key)
    }

    private fun assembleDetails(
        currentPerson: Person,
        interview: Interview,
    ): InterviewDetails {
        val candidate =
            personRepository.findById(interview.candidateId)
                ?: throw PersonNotFoundException()
        val teamlead =
            personRepository.findById(interview.teamleadId)
                ?: throw PersonNotFoundException()
        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()

        val feedback =
            if (currentPerson.role == PersonRole.CANDIDATE) {
                null
            } else {
                interviewFeedbackRepository.findByInterviewId(interview.id)
            }

        val application =
            applicationRepository.findByCandidateIdAndVacancyId(
                candidateId = candidate.id,
                vacancyId = interview.vacancyId,
            )

        return InterviewDetails(
            interview = interview,
            applicationId = application?.id ?: ApplicationId.generate(),
            candidate = candidate,
            teamlead = teamlead,
            vacancy = vacancy,
            feedback = feedback,
        )
    }
}
