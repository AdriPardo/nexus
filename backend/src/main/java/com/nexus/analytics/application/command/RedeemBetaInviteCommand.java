package com.nexus.analytics.application.command;

import java.util.UUID;

public record RedeemBetaInviteCommand(
    UUID userId,
    String code
) {
}
