package com.nexus.group.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataGroupMemberRepository extends JpaRepository<GroupMemberJpaEntity, UUID> {

    List<GroupMemberJpaEntity> findByGroupId(UUID groupId);

    Optional<GroupMemberJpaEntity> findByGroupIdAndUserId(UUID groupId, UUID userId);

    void deleteByGroupIdAndUserId(UUID groupId, UUID userId);

    @Query("""
        select g from GroupJpaEntity g
        join GroupMemberJpaEntity m on m.groupId = g.id
        where m.userId = :userId and g.status = 'ACTIVE'
        order by g.updatedAt desc
        """)
    List<GroupJpaEntity> findActiveGroupsForUser(@Param("userId") UUID userId);
}
