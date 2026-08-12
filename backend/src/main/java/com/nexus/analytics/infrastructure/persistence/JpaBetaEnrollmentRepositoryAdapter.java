package com.nexus.analytics.infrastructure.persistence;

import com.nexus.analytics.application.BetaEnrollmentRepository;
import com.nexus.analytics.domain.BetaEnrollment;
import com.nexus.analytics.domain.BetaEnrollmentSource;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaBetaEnrollmentRepositoryAdapter implements BetaEnrollmentRepository {

    private final SpringDataBetaEnrollmentRepository repository;

    public JpaBetaEnrollmentRepositoryAdapter(SpringDataBetaEnrollmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public BetaEnrollment save(BetaEnrollment enrollment) {
        return toDomain(repository.save(toEntity(enrollment)));
    }

    @Override
    public Optional<BetaEnrollment> findByUserId(UUID userId) {
        return repository.findByUserId(userId).map(this::toDomain);
    }

    private BetaEnrollmentJpaEntity toEntity(BetaEnrollment enrollment) {
        BetaEnrollmentJpaEntity entity = new BetaEnrollmentJpaEntity();
        entity.setId(enrollment.id());
        entity.setUserId(enrollment.userId());
        entity.setInviteCodeId(enrollment.inviteCodeId());
        entity.setSource(enrollment.source().name());
        entity.setEnrolledAt(enrollment.enrolledAt());
        return entity;
    }

    private BetaEnrollment toDomain(BetaEnrollmentJpaEntity entity) {
        return new BetaEnrollment(
            entity.getId(),
            entity.getUserId(),
            entity.getInviteCodeId(),
            BetaEnrollmentSource.valueOf(entity.getSource()),
            entity.getEnrolledAt()
        );
    }
}
