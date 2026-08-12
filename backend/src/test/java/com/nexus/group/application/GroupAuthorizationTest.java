package com.nexus.group.application;

import com.nexus.group.domain.FriendGroup;
import com.nexus.group.domain.GroupMember;
import com.nexus.group.domain.GroupMemberRole;
import com.nexus.group.domain.GroupStatus;
import com.nexus.shared.domain.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GroupAuthorizationTest {

    private GroupRepository groupRepository;
    private GroupMemberRepository groupMemberRepository;
    private GroupAuthorizationService authorizationService;

    @BeforeEach
    void setUp() {
        groupRepository = mock(GroupRepository.class);
        groupMemberRepository = mock(GroupMemberRepository.class);
        authorizationService = new GroupAuthorizationService(groupRepository, groupMemberRepository);
    }

    @Test
    void userCannotAccessGroupTheyDoNotBelongTo() {
        UUID groupId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UUID outsiderId = UUID.randomUUID();

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group(groupId, memberId)));
        when(groupMemberRepository.findByGroupId(groupId)).thenReturn(List.of(member(groupId, memberId)));

        assertThatThrownBy(() -> authorizationService.requireMemberAccess(groupId, outsiderId))
            .isInstanceOf(DomainException.class)
            .hasMessage("User cannot access this group");
    }

    private FriendGroup group(UUID id, UUID ownerId) {
        return new FriendGroup(
            id,
            ownerId,
            "Los del futbol",
            null,
            GroupStatus.ACTIVE,
            OffsetDateTime.now(),
            OffsetDateTime.now()
        );
    }

    private GroupMember member(UUID groupId, UUID userId) {
        return new GroupMember(UUID.randomUUID(), groupId, userId, GroupMemberRole.MEMBER, OffsetDateTime.now());
    }
}
