package com.nexus.group.infrastructure.persistence;

import com.nexus.group.application.GroupRepository;
import com.nexus.group.domain.FriendGroup;
import com.nexus.group.domain.GroupStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaGroupRepositoryAdapter implements GroupRepository {

    private final SpringDataGroupRepository groupRepository;
    private final SpringDataGroupMemberRepository groupMemberRepository;

    public JpaGroupRepositoryAdapter(
        SpringDataGroupRepository groupRepository,
        SpringDataGroupMemberRepository groupMemberRepository
    ) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    @Override
    public FriendGroup save(FriendGroup group) {
        return toDomain(groupRepository.save(toEntity(group)));
    }

    @Override
    public Optional<FriendGroup> findById(UUID groupId) {
        return groupRepository.findById(groupId).map(this::toDomain);
    }

    @Override
    public List<FriendGroup> findByMemberUserId(UUID userId) {
        return groupMemberRepository.findActiveGroupsForUser(userId).stream().map(this::toDomain).toList();
    }

    private GroupJpaEntity toEntity(FriendGroup group) {
        GroupJpaEntity entity = new GroupJpaEntity();
        entity.setId(group.id());
        entity.setOwnerId(group.ownerId());
        entity.setName(group.name());
        entity.setAvatarUrl(group.avatarUrl());
        entity.setStatus(group.status().name());
        entity.setCreatedAt(group.createdAt());
        entity.setUpdatedAt(group.updatedAt());
        return entity;
    }

    private FriendGroup toDomain(GroupJpaEntity entity) {
        return new FriendGroup(
            entity.getId(),
            entity.getOwnerId(),
            entity.getName(),
            entity.getAvatarUrl(),
            GroupStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
