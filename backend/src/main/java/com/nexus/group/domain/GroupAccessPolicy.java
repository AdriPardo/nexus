package com.nexus.group.domain;

import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

public final class GroupAccessPolicy {

    private GroupAccessPolicy() {
    }

    public static void ensureMember(UUID userId, List<GroupMember> members) {
        boolean allowed = members.stream().anyMatch(member -> member.userId().equals(userId));
        if (!allowed) {
            throw new DomainException("GROUP_ACCESS_DENIED", "User cannot access this group", HttpStatus.FORBIDDEN);
        }
    }

    public static void ensureOwner(UUID userId, FriendGroup group) {
        if (!group.ownerId().equals(userId)) {
            throw new DomainException("GROUP_OWNER_REQUIRED", "Only the group owner can perform this action", HttpStatus.FORBIDDEN);
        }
    }
}
