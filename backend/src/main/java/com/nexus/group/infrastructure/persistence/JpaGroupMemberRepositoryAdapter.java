package com.nexus.group.infrastructure.persistence;

import com.nexus.group.application.GroupMemberRepository;
import com.nexus.group.domain.GroupMember;
import com.nexus.group.domain.GroupMemberRole;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaGroupMemberRepositoryAdapter implements GroupMemberRepository {

    private final SpringDataGroupMemberRepository repository;

    public JpaGroupMemberRepositoryAdapter(SpringDataGroupMemberRepository repository) {
        this.repository = repository;
    }

    @Override
    public GroupMember save(GroupMember member) {
        return toDomain(repository.save(toEntity(member)));
    }

    @Override
    public List<GroupMember> findByGroupId(UUID groupId) {
        return repository.findByGroupId(groupId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId) {
        return repository.findByGroupIdAndUserId(groupId, userId).map(this::toDomain);
    }

    @Override
    public void deleteByGroupIdAndUserId(UUID groupId, UUID userId) {
        repository.deleteByGroupIdAndUserId(groupId, userId);
    }

    private GroupMemberJpaEntity toEntity(GroupMember member) {
        GroupMemberJpaEntity entity = new GroupMemberJpaEntity();
        entity.setId(member.id());
        entity.setGroupId(member.groupId());
        entity.setUserId(member.userId());
        entity.setRole(member.role().name());
        entity.setJoinedAt(member.joinedAt());
        return entity;
    }

    private GroupMember toDomain(GroupMemberJpaEntity entity) {
        return new GroupMember(
            entity.getId(),
            entity.getGroupId(),
            entity.getUserId(),
            GroupMemberRole.valueOf(entity.getRole()),
            entity.getJoinedAt()
        );
    }
}
