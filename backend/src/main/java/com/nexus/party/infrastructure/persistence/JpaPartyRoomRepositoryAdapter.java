package com.nexus.party.infrastructure.persistence;

import com.nexus.party.application.PartyRoomRepository;
import com.nexus.party.domain.PartyRoom;
import com.nexus.party.domain.PartyRoomStatus;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPartyRoomRepositoryAdapter implements PartyRoomRepository {

    private final SpringDataPartyRoomRepository repository;

    public JpaPartyRoomRepositoryAdapter(SpringDataPartyRoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public PartyRoom save(PartyRoom room) {
        return toDomain(repository.save(toEntity(room)));
    }

    @Override
    public Optional<PartyRoom> findById(UUID roomId) {
        return repository.findById(roomId).map(this::toDomain);
    }

    @Override
    public Optional<PartyRoom> findByCode(String code) {
        return repository.findByCode(code).map(this::toDomain);
    }

    private PartyRoomJpaEntity toEntity(PartyRoom room) {
        PartyRoomJpaEntity entity = new PartyRoomJpaEntity();
        entity.setId(room.id());
        entity.setHostUserId(room.hostUserId());
        entity.setName(room.name());
        entity.setCode(room.code());
        entity.setStatus(room.status().name());
        entity.setExpiresAt(room.expiresAt());
        entity.setCreatedAt(room.createdAt());
        return entity;
    }

    private PartyRoom toDomain(PartyRoomJpaEntity entity) {
        return new PartyRoom(
            entity.getId(),
            entity.getHostUserId(),
            entity.getName(),
            entity.getCode(),
            PartyRoomStatus.valueOf(entity.getStatus()),
            entity.getExpiresAt(),
            entity.getCreatedAt()
        );
    }
}
