package com.nexus.party.infrastructure.persistence;

import com.nexus.party.application.PartyGuestSessionRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPartyGuestSessionRepositoryAdapter implements PartyGuestSessionRepository {

    private final SpringDataPartyGuestSessionRepository repository;

    public JpaPartyGuestSessionRepositoryAdapter(SpringDataPartyGuestSessionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(UUID sessionId, UUID roomId, UUID participantId, String tokenHash, OffsetDateTime expiresAt, OffsetDateTime createdAt) {
        PartyGuestSessionJpaEntity entity = new PartyGuestSessionJpaEntity();
        entity.setId(sessionId);
        entity.setRoomId(roomId);
        entity.setParticipantId(participantId);
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(expiresAt);
        entity.setCreatedAt(createdAt);
        repository.save(entity);
    }

    @Override
    public Optional<GuestSessionRecord> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash)
            .map(entity -> new GuestSessionRecord(
                entity.getId(),
                entity.getRoomId(),
                entity.getParticipantId(),
                entity.getTokenHash(),
                entity.getExpiresAt()
            ));
    }
}
