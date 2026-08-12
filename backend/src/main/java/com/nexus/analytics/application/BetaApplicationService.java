package com.nexus.analytics.application;

import com.nexus.analytics.application.command.RedeemBetaInviteCommand;
import com.nexus.analytics.domain.BetaEnrollment;
import com.nexus.analytics.domain.BetaEnrollmentSource;
import com.nexus.analytics.domain.BetaInviteCode;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BetaApplicationService {

    private final BetaEnrollmentRepository betaEnrollmentRepository;
    private final BetaInviteCodeRepository betaInviteCodeRepository;
    private final BetaProperties betaProperties;
    private final ClockPort clockPort;

    public BetaApplicationService(
        BetaEnrollmentRepository betaEnrollmentRepository,
        BetaInviteCodeRepository betaInviteCodeRepository,
        BetaProperties betaProperties,
        ClockPort clockPort
    ) {
        this.betaEnrollmentRepository = betaEnrollmentRepository;
        this.betaInviteCodeRepository = betaInviteCodeRepository;
        this.betaProperties = betaProperties;
        this.clockPort = clockPort;
    }

    @Transactional(readOnly = true)
    public BetaStatusView getStatus(UUID userId) {
        boolean enrolled = betaEnrollmentRepository.findByUserId(userId).isPresent();
        return new BetaStatusView(
            betaProperties.closedBetaEnabled(),
            betaProperties.requireEnrollment(),
            enrolled
        );
    }

    @Transactional
    public BetaStatusView redeemInvite(RedeemBetaInviteCommand command) {
        if (!betaProperties.closedBetaEnabled()) {
            throw new DomainException("BETA_DISABLED", "Closed beta is not enabled", HttpStatus.BAD_REQUEST);
        }

        if (betaEnrollmentRepository.findByUserId(command.userId()).isPresent()) {
            return getStatus(command.userId());
        }

        String normalizedCode = normalizeCode(command.code());
        BetaInviteCode inviteCode = betaInviteCodeRepository.findByCodeNormalized(normalizedCode)
            .orElseThrow(() -> new DomainException("BETA_CODE_INVALID", "Invite code is invalid", HttpStatus.BAD_REQUEST));

        BetaInviteCode redeemed = inviteCode.redeem(clockPort.now());
        betaInviteCodeRepository.save(redeemed);

        betaEnrollmentRepository.save(new BetaEnrollment(
            UUID.randomUUID(),
            command.userId(),
            redeemed.id(),
            BetaEnrollmentSource.INVITE_CODE,
            clockPort.now()
        ));

        return getStatus(command.userId());
    }

    @Transactional(readOnly = true)
    public void requireEnrollment(UUID userId) {
        if (!betaProperties.closedBetaEnabled() || !betaProperties.requireEnrollment()) {
            return;
        }
        if (betaEnrollmentRepository.findByUserId(userId).isEmpty()) {
            throw new DomainException("BETA_ENROLLMENT_REQUIRED", "Closed beta enrollment required", HttpStatus.FORBIDDEN);
        }
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new DomainException("BETA_CODE_INVALID", "Invite code is invalid", HttpStatus.BAD_REQUEST);
        }
        return code.trim().toUpperCase();
    }

    public record BetaStatusView(
        boolean closedBetaEnabled,
        boolean requireEnrollment,
        boolean enrolled
    ) {
    }
}
