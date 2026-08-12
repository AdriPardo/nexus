package com.nexus.group.application;

import com.nexus.group.domain.FriendGroup;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupRepository {

    FriendGroup save(FriendGroup group);

    Optional<FriendGroup> findById(UUID groupId);

    List<FriendGroup> findByMemberUserId(UUID userId);
}
