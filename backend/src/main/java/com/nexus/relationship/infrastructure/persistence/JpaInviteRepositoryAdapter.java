package com.nexus.relationship.infrastructure.persistence;

import com.nexus.relationship.application.InviteRepository;
import com.nexus.relationship.domain.Invite;
import com.nexus.relationship.domain.InviteStatus;
import com.nexus.relationship.domain.InviteType;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaInviteRepositoryAdapter implements InviteRepository {

    private final SpringDataInviteRepository repository;

    public JpaInviteRepositoryAdapter(SpringDataInviteRepository repository) {
        this.repository = repository;
    }

    @Override
    public Invite save(Invite invite) {
        return toDomain(repository.save(toEntity(invite)));
    }

    @Override
    public Optional<Invite> findByToken(String token) {
        return repository.findByToken(token).map(this::toDomain);
    }

    @Override
    public Optional<Invite> findActiveByTarget(InviteType type, UUID targetId) {
        return repository.findByTypeAndTargetIdAndStatus(type.name(), targetId, InviteStatus.ACTIVE.name())
            .map(this::toDomain);
    }

    private InviteJpaEntity toEntity(Invite invite) {
        InviteJpaEntity entity = new InviteJpaEntity();
        entity.setId(invite.id());
        entity.setType(invite.type().name());
        entity.setTargetId(invite.targetId());
        entity.setToken(invite.token());
        entity.setCreatedBy(invite.createdBy());
        entity.setExpiresAt(invite.expiresAt());
        entity.setMaxUses(invite.maxUses());
        entity.setCurrentUses(invite.currentUses());
        entity.setStatus(invite.status().name());
        entity.setCreatedAt(invite.createdAt());
        return entity;
    }

    private Invite toDomain(InviteJpaEntity entity) {
        return new Invite(
            entity.getId(),
            InviteType.valueOf(entity.getType()),
            entity.getTargetId(),
            entity.getToken(),
            entity.getCreatedBy(),
            entity.getExpiresAt(),
            entity.getMaxUses(),
            entity.getCurrentUses(),
            InviteStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt()
        );
    }
}
