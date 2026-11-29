package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationReservation
import ru.ifmo.se.api.domain.recruitment.ApplicationReservationRepository
import java.time.Instant

@Repository
class ApplicationReservationRepositoryImpl(
    private val repo: JpaApplicationReservationRepository,
    private val mapper: ApplicationReservationEntityMapper,
) : ApplicationReservationRepository {
    override fun findByApplicationId(applicationId: ApplicationId): ApplicationReservation? =
        repo.findByApplicationId(applicationId.value)?.let(mapper::toDomain)

    override fun save(reservation: ApplicationReservation): ApplicationReservation =
        mapper.toDomain(repo.save(mapper.toEntity(reservation)))

    override fun deleteByApplicationId(applicationId: ApplicationId) {
        repo.deleteByApplicationId(applicationId.value)
    }

    override fun deleteAllExpired(now: Instant): Int = repo.deleteByExpiresAtBefore(now)
}
