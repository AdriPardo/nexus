package com.nexus.user.application;

import com.nexus.user.domain.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findById(UUID userId);

    Optional<User> findByEmail(String email);

    Optional<User> findByNormalizedUsername(String normalizedUsername);

    User save(User user);
}
