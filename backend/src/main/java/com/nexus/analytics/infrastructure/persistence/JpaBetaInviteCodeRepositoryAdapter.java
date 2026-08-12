package com.nexus.analytics.infrastructure.persistence;

import com.nexus.analytics.application.BetaInviteCodeRepository;
import com.nexus.analytics.domain.BetaInviteCode;
import com.nexus.analytics.domain.BetaInviteCodeStatus;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaBetaInviteCodeRepositoryAdapter implements BetaInviteCodeRepository {

    private final SpringDataBetaInviteCodeRepository repository;

    public JpaBetaInviteCodeRepositoryAdapter(SpringDataBetaInviteCodeRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<BetaInviteCode> findByCodeNormalized(String code) {
        return repository.findByCodeNormalized(code).map(this::toDomain);
    }

    @Override
    public BetaInviteCode save(BetaInviteCode inviteCode) {
        return toDomain(repository.save(toEntity(inviteCode)));
    }

    private BetaInviteCodeJpaEntity toEntity(BetaInviteCode inviteCode) {
        BetaInviteCodeJpaEntity entity = new BetaInviteCodeJpaEntity();
        entity.setId(inviteCode.id());
        entity.setCode(inviteCode.code());
        entity.setMaxUses(inviteCode.maxUses());
        entity.setUsedCount(inviteCode.usedCount());
        entity.setExpiresAt(inviteCode.expiresAt());
        entity.setStatus(inviteCode.status().name());
        entity.setCreatedAt(inviteCode.createdAt());
        return entity;
    }

    private BetaInviteCode toDomain(BetaInviteCodeJpaEntity entity) {
        return new BetaInviteCode(
            entity.getId(),
            entity.getCode(),
            entity.getMaxUses(),
            entity.getUsedCount(),
            entity.getExpiresAt(),
            BetaInviteCodeStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt()
        );
    }
}
