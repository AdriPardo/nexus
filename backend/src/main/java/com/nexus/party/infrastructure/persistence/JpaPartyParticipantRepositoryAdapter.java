package com.nexus.party.infrastructure.persistence;

import com.nexus.party.application.PartyParticipantRepository;
import com.nexus.party.domain.PartyParticipant;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPartyParticipantRepositoryAdapter implements PartyParticipantRepository {

    private final SpringDataPartyParticipantRepository repository;

    public JpaPartyParticipantRepositoryAdapter(SpringDataPartyParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public PartyParticipant save(PartyParticipant participant) {
        return toDomain(repository.save(toEntity(participant)));
    }

    @Override
    public List<PartyParticipant> findByRoomId(UUID roomId) {
        return repository.findByRoomId(roomId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<PartyParticipant> findByRoomIdAndUserId(UUID roomId, UUID userId) {
        return repository.findByRoomIdAndUserId(roomId, userId).map(this::toDomain);
    }

    @Override
    public Optional<PartyParticipant> findById(UUID participantId) {
        return repository.findById(participantId).map(this::toDomain);
    }

    private PartyParticipantJpaEntity toEntity(PartyParticipant participant) {
        PartyParticipantJpaEntity entity = new PartyParticipantJpaEntity();
        entity.setId(participant.id());
        entity.setRoomId(participant.roomId());
        entity.setUserId(participant.userId());
        entity.setGuestId(participant.guestId());
        entity.setDisplayName(participant.displayName());
        entity.setJoinedAt(participant.joinedAt());
        return entity;
    }

    private PartyParticipant toDomain(PartyParticipantJpaEntity entity) {
        return new PartyParticipant(
            entity.getId(),
            entity.getRoomId(),
            entity.getUserId(),
            entity.getGuestId(),
            entity.getDisplayName(),
            entity.getJoinedAt()
        );
    }
}
