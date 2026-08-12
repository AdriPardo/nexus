package com.nexus.analytics.application;

import com.nexus.analytics.application.command.RedeemBetaInviteCommand;
import com.nexus.analytics.domain.BetaEnrollment;
import com.nexus.analytics.domain.BetaEnrollmentSource;
import com.nexus.analytics.domain.BetaInviteCode;
import com.nexus.analytics.domain.BetaInviteCodeStatus;
import com.nexus.shared.domain.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BetaApplicationServiceTest {

    private InMemoryBetaEnrollmentRepository enrollmentRepository;
    private InMemoryBetaInviteCodeRepository inviteCodeRepository;
    private BetaApplicationService service;

    private final OffsetDateTime now = OffsetDateTime.parse("2026-08-12T10:00:00Z");

    @BeforeEach
    void setUp() {
        enrollmentRepository = new InMemoryBetaEnrollmentRepository();
        inviteCodeRepository = new InMemoryBetaInviteCodeRepository();
        service = new BetaApplicationService(
            enrollmentRepository,
            inviteCodeRepository,
            new BetaProperties(true, true),
            () -> now
        );
    }

    @Test
    void redeemsValidInviteCode() {
        UUID userId = UUID.randomUUID();
        UUID codeId = UUID.randomUUID();
        inviteCodeRepository.save(activeCode(codeId, "NEXUS2026", 10, 0));

        BetaApplicationService.BetaStatusView status = service.redeemInvite(
            new RedeemBetaInviteCommand(userId, "nexus2026")
        );

        assertThat(status.enrolled()).isTrue();
        assertThat(enrollmentRepository.findByUserId(userId)).isPresent();
        assertThat(inviteCodeRepository.findByCodeNormalized("NEXUS2026").orElseThrow().usedCount()).isEqualTo(1);
    }

    @Test
    void rejectsInvalidInviteCode() {
        assertThatThrownBy(() -> service.redeemInvite(
            new RedeemBetaInviteCommand(UUID.randomUUID(), "INVALID")
        ))
            .isInstanceOf(DomainException.class)
            .extracting("code")
            .isEqualTo("BETA_CODE_INVALID");
    }

    @Test
    void requireEnrollmentBlocksWhenNotEnrolled() {
        assertThatThrownBy(() -> service.requireEnrollment(UUID.randomUUID()))
            .isInstanceOf(DomainException.class)
            .extracting("code")
            .isEqualTo("BETA_ENROLLMENT_REQUIRED");
    }

    @Test
    void requireEnrollmentAllowsWhenEnrolled() {
        UUID userId = UUID.randomUUID();
        enrollmentRepository.save(new BetaEnrollment(
            UUID.randomUUID(),
            userId,
            UUID.randomUUID(),
            BetaEnrollmentSource.INVITE_CODE,
            now
        ));

        service.requireEnrollment(userId);
    }

    private BetaInviteCode activeCode(UUID id, String code, int maxUses, int usedCount) {
        return new BetaInviteCode(id, code, maxUses, usedCount, null, BetaInviteCodeStatus.ACTIVE, now);
    }

    private static final class InMemoryBetaEnrollmentRepository implements BetaEnrollmentRepository {
        private BetaEnrollment enrollment;

        @Override
        public BetaEnrollment save(BetaEnrollment enrollment) {
            this.enrollment = enrollment;
            return enrollment;
        }

        @Override
        public Optional<BetaEnrollment> findByUserId(UUID userId) {
            if (enrollment != null && enrollment.userId().equals(userId)) {
                return Optional.of(enrollment);
            }
            return Optional.empty();
        }
    }

    private static final class InMemoryBetaInviteCodeRepository implements BetaInviteCodeRepository {
        private BetaInviteCode inviteCode;

        @Override
        public Optional<BetaInviteCode> findByCodeNormalized(String code) {
            if (inviteCode != null && inviteCode.code().equalsIgnoreCase(code)) {
                return Optional.of(inviteCode);
            }
            return Optional.empty();
        }

        @Override
        public BetaInviteCode save(BetaInviteCode inviteCode) {
            this.inviteCode = inviteCode;
            return inviteCode;
        }
    }
}
