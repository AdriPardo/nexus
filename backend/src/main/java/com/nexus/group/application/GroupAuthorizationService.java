package com.nexus.group.application;

import com.nexus.group.domain.FriendGroup;
import com.nexus.group.domain.GroupAccessPolicy;
import com.nexus.group.domain.GroupMember;
import com.nexus.group.domain.GroupStatus;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class GroupAuthorizationService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    public GroupAuthorizationService(GroupRepository groupRepository, GroupMemberRepository groupMemberRepository) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    public FriendGroup requireMemberAccess(UUID groupId, UUID userId) {
        FriendGroup group = groupRepository.findById(groupId)
            .orElseThrow(() -> new DomainException("GROUP_NOT_FOUND", "Group was not found", HttpStatus.NOT_FOUND));

        if (group.status() != GroupStatus.ACTIVE) {
            throw new DomainException("GROUP_NOT_ACTIVE", "Group is not active", HttpStatus.GONE);
        }

        List<GroupMember> members = groupMemberRepository.findByGroupId(groupId);
        GroupAccessPolicy.ensureMember(userId, members);
        return group;
    }

    public void ensureActiveGroupContext(UUID groupId, UUID userId) {
        requireMemberAccess(groupId, userId);
    }
}
