package com.nexus.identity.application.command;

public record AuthenticateWithAppleCommand(
    String identityToken,
    String deviceId,
    String deviceName
) {
}
