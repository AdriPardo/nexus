package com.nexus.relationship.application;

import com.nexus.relationship.domain.Invite;
import com.nexus.relationship.domain.InviteType;

import java.util.Optional;
import java.util.UUID;

public interface InviteRepository {

    Invite save(Invite invite);

    Optional<Invite> findByToken(String token);

    Optional<Invite> findActiveByTarget(InviteType type, UUID targetId);
}
