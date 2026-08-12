package com.nexus.analytics.domain;

import com.nexus.shared.domain.DomainException;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BetaInviteCodeTest {

    private final OffsetDateTime now = OffsetDateTime.parse("2026-08-12T10:00:00Z");

    @Test
    void redeemIncrementsUsedCount() {
        BetaInviteCode code = new BetaInviteCode(
            UUID.randomUUID(),
            "NEXUS2026",
            2,
            1,
            null,
            BetaInviteCodeStatus.ACTIVE,
            now
        );

        BetaInviteCode redeemed = code.redeem(now);

        assertThat(redeemed.usedCount()).isEqualTo(2);
    }

    @Test
    void redeemFailsWhenExhausted() {
        BetaInviteCode code = new BetaInviteCode(
            UUID.randomUUID(),
            "NEXUS2026",
            1,
            1,
            null,
            BetaInviteCodeStatus.ACTIVE,
            now
        );

        assertThatThrownBy(() -> code.redeem(now))
            .isInstanceOf(DomainException.class)
            .extracting("code")
            .isEqualTo("BETA_CODE_EXHAUSTED");
    }

    @Test
    void redeemFailsWhenExpired() {
        BetaInviteCode code = new BetaInviteCode(
            UUID.randomUUID(),
            "NEXUS2026",
            10,
            0,
            OffsetDateTime.parse("2026-08-11T10:00:00Z"),
            BetaInviteCodeStatus.ACTIVE,
            now
        );

        assertThatThrownBy(() -> code.redeem(now))
            .isInstanceOf(DomainException.class)
            .extracting("code")
            .isEqualTo("BETA_CODE_EXPIRED");
    }
}
