package com.nexus.analytics.application;

import com.nexus.analytics.domain.BetaInviteCode;

import java.util.Optional;

public interface BetaInviteCodeRepository {

    Optional<BetaInviteCode> findByCodeNormalized(String code);

    BetaInviteCode save(BetaInviteCode inviteCode);
}
