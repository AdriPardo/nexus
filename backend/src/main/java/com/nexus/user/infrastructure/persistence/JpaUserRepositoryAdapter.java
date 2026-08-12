package com.nexus.user.infrastructure.persistence;

import com.nexus.user.application.UserRepository;
import com.nexus.user.domain.User;
import com.nexus.user.domain.UserStatus;
import com.nexus.user.domain.UsernameNormalizer;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaUserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository repository;

    public JpaUserRepositoryAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<User> findById(UUID userId) {
        return repository.findById(userId).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(this::toDomain);
    }

    @Override
    public Optional<User> findByNormalizedUsername(String normalizedUsername) {
        return repository.findByUsernameNormalized(normalizedUsername).map(this::toDomain);
    }

    @Override
    public User save(User user) {
        return toDomain(repository.save(toEntity(user)));
    }

    private UserJpaEntity toEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.id());
        entity.setEmail(user.email());
        entity.setUsername(user.username());
        entity.setUsernameNormalized(UsernameNormalizer.normalize(user.username()));
        entity.setDisplayName(user.displayName());
        entity.setAvatarUrl(user.avatarUrl());
        entity.setBirthDate(user.birthDate());
        entity.setCountryCode(user.countryCode());
        entity.setTimezone(user.timezone());
        entity.setStatus(user.status().name());
        entity.setCreatedAt(user.createdAt());
        entity.setUpdatedAt(user.updatedAt());
        entity.setLastActiveAt(user.lastActiveAt());
        return entity;
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
            entity.getId(),
            entity.getEmail(),
            entity.getUsername(),
            entity.getDisplayName(),
            entity.getAvatarUrl(),
            entity.getBirthDate(),
            entity.getCountryCode(),
            entity.getTimezone(),
            UserStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getLastActiveAt()
        );
    }
}
