package com.nexus.identity.application.command;

public record RefreshSessionCommand(
    String refreshToken,
    String deviceId
) {
}
