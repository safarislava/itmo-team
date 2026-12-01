package ru.ifmo.se.api.presentation.recruitment

import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import ru.ifmo.se.api.application.person.CreateFormCommand
import ru.ifmo.se.api.application.recruitment.ApplicationScoreService
import ru.ifmo.se.api.application.recruitment.ApplicationService
import ru.ifmo.se.api.application.recruitment.CreateApplicationCommand
import ru.ifmo.se.api.application.recruitment.HireCandidateCommand
import ru.ifmo.se.api.application.recruitment.UpdateApplicationStatusCommand
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.SortDirection
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.recruitment.ApplicationBadRequestException
import ru.ifmo.se.api.domain.recruitment.ApplicationFilter
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyId
import ru.ifmo.se.api.infrastructure.security.annotation.RequiresRole
import ru.ifmo.se.api.presentation.common.PageResponse
import ru.ifmo.se.api.presentation.common.toPageResponse
import ru.ifmo.se.api.presentation.common.toSortDirectionOrNull
import ru.ifmo.se.api.presentation.person.PersonResponse
import ru.ifmo.se.api.presentation.person.PersonResponseMapper
import java.util.UUID

@Validated
@RestController
@RequestMapping("/api/applications")
class ApplicationController(
    private val applicationService: ApplicationService,
    private val applicationResponseMapper: ApplicationResponseMapper,
    private val applicationScoreService: ApplicationScoreService,
    private val scoreMetricsResponseMapper: ScoreMetricsResponseMapper,
    private val personResponseMapper: PersonResponseMapper,
) {
    @PostMapping
    @RequiresRole(PersonRole.CANDIDATE)
    fun createApplication(
        @AuthenticationPrincipal currentPerson: Person,
        @Valid @RequestBody request: ApplicationCreateRequest,
    ): ResponseEntity<ApplicationResponse> {
        val inlineFormCommand =
            request.form?.let {
                CreateFormCommand(
                    university = it.university,
                    motivation = it.motivation,
                    petProjects = it.petProjects,
                    jobExp = it.jobExp,
                    workFormat = it.workFormat,
                    skillIds = it.skillIds,
                )
            }

        val command =
            CreateApplicationCommand(
                vacancyId = VacancyId(request.vacancyId),
                resumeId = ResumeId(request.resumeId),
                formId = request.formId?.let { FormId(it) },
                inlineForm = inlineFormCommand,
                personalDataConsent = request.personalDataConsent,
            )

        val created = applicationService.createApplication(currentPerson, command)
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationResponseMapper.toResponse(created))
    }

    @GetMapping
    @RequiresRole(
        PersonRole.CANDIDATE,
        PersonRole.HR,
        PersonRole.TEAM_LEAD,
        PersonRole.MANAGER,
        PersonRole.ADMIN,
    )
    fun getApplications(
        @AuthenticationPrincipal currentPerson: Person,
        @Min(0) @RequestParam(defaultValue = "0") page: Int,
        @Min(1) @Max(100) @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(defaultValue = "id") sort: String,
        @RequestParam(defaultValue = "asc") order: String,
        @RequestParam(required = false) vacancyId: UUID?,
        @RequestParam(required = false) teamId: UUID?,
        @RequestParam(required = false) candidateId: UUID?,
        @RequestParam(required = false) status: ApplicationStatus?,
    ): ResponseEntity<PageResponse<ApplicationResponse>> {
        val allowedSorts = setOf("id", "status")
        if (sort !in allowedSorts) {
            throw ApplicationBadRequestException("Invalid sort column: $sort. Allowed: $allowedSorts")
        }

        val sortDirection =
            order.toSortDirectionOrNull()
                ?: throw ApplicationBadRequestException("Invalid order: $order. Allowed: asc, desc")

        val pageQuery =
            PageQuery(
                pageNumber = page,
                pageSize = size,
                sortBy = sort,
                sortOrder = sortDirection,
            )

        val filter =
            ApplicationFilter(
                vacancyId = vacancyId?.let { VacancyId(it) },
                teamId = teamId?.let { TeamId(it) },
                candidateId = candidateId?.let { PersonId(it) },
                status = status,
            )

        val pageResult =
            applicationService.getApplications(
                currentPerson = currentPerson,
                pageQuery = pageQuery,
                filter = filter,
            )

        return ResponseEntity.ok(pageResult.toPageResponse(size, applicationResponseMapper::toResponse))
    }

    @GetMapping("/{applicationId}")
    @RequiresRole(
        PersonRole.CANDIDATE,
        PersonRole.HR,
        PersonRole.TEAM_LEAD,
        PersonRole.MANAGER,
        PersonRole.ADMIN,
    )
    fun getApplication(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable applicationId: UUID,
    ): ResponseEntity<ApplicationResponse> {
        val application = applicationService.getApplication(currentPerson, ApplicationId(applicationId))
        return ResponseEntity.ok(applicationResponseMapper.toResponse(application))
    }

    @PutMapping("/{applicationId}/status")
    @RequiresRole(PersonRole.HR, PersonRole.TEAM_LEAD, PersonRole.ADMIN)
    fun updateStatus(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable applicationId: UUID,
        @Valid @RequestBody request: ApplicationStatusRequest,
    ): ResponseEntity<Void> {
        val command = UpdateApplicationStatusCommand(request.status)
        applicationService.updateStatus(currentPerson, ApplicationId(applicationId), command)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{applicationId}/score")
    @RequiresRole(PersonRole.TEAM_LEAD, PersonRole.HR, PersonRole.ADMIN)
    fun getApplicationScore(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable applicationId: UUID,
    ): ResponseEntity<ScoreMetricsResponse> {
        val score = applicationScoreService.getScore(currentPerson, ApplicationId(applicationId))
        return ResponseEntity.ok(scoreMetricsResponseMapper.toResponse(score))
    }

    @PutMapping("/{applicationId}/employment")
    @RequiresRole(PersonRole.HR, PersonRole.ADMIN)
    fun hireCandidate(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable applicationId: UUID,
        @RequestBody(required = false) request: EmploymentRequest?,
    ): ResponseEntity<PersonResponse> {
        val command =
            HireCandidateCommand(
                applicationId = ApplicationId(applicationId),
                closeVacancy = request?.closeVacancy ?: false,
            )
        val person = applicationService.hireCandidate(currentPerson, command)
        return ResponseEntity.status(HttpStatus.CREATED).body(personResponseMapper.toResponse(person))
    }
}
