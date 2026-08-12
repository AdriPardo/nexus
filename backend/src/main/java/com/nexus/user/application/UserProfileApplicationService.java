package com.nexus.user.application;

import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import com.nexus.user.application.command.UpdateMyProfileCommand;
import com.nexus.user.domain.User;
import com.nexus.user.domain.UserStatus;
import com.nexus.user.domain.UsernameNormalizer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserProfileApplicationService {

    private final UserRepository userRepository;
    private final ClockPort clockPort;

    public UserProfileApplicationService(UserRepository userRepository, ClockPort clockPort) {
        this.userRepository = userRepository;
        this.clockPort = clockPort;
    }

    @Transactional(readOnly = true)
    public User getMe(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "User was not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public User updateMyProfile(UpdateMyProfileCommand command) {
        User current = getMe(command.userId());
        ensureActive(current);

        String normalizedUsername = UsernameNormalizer.normalize(command.username());
        userRepository.findByNormalizedUsername(normalizedUsername)
            .filter(existing -> !existing.id().equals(current.id()))
            .ifPresent(existing -> {
                throw new DomainException("USERNAME_ALREADY_TAKEN", "Username is already taken", HttpStatus.CONFLICT);
            });

        User updated = new User(
            current.id(),
            current.email(),
            normalizedUsername,
            command.displayName(),
            command.avatarUrl(),
            command.birthDate(),
            command.countryCode(),
            command.timezone(),
            current.status(),
            current.createdAt(),
            clockPort.now(),
            clockPort.now()
        );
        return userRepository.save(updated);
    }

    @Transactional
    public void deleteMyAccount(UUID userId) {
        User current = getMe(userId);
        User deleted = new User(
            current.id(),
            current.email(),
            current.username(),
            current.displayName(),
            current.avatarUrl(),
            current.birthDate(),
            current.countryCode(),
            current.timezone(),
            UserStatus.DELETED,
            current.createdAt(),
            clockPort.now(),
            current.lastActiveAt()
        );
        userRepository.save(deleted);
    }

    private void ensureActive(User user) {
        if (user.status() != UserStatus.ACTIVE) {
            throw new DomainException("USER_NOT_ACTIVE", "User account is not active", HttpStatus.FORBIDDEN);
        }
    }
}
