package com.nexus.identity.infrastructure.persistence;

import com.nexus.identity.application.AppleAccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaAppleAccountRepositoryAdapter implements AppleAccountRepository {

    private final SpringDataAppleAccountRepository repository;

    public JpaAppleAccountRepositoryAdapter(SpringDataAppleAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<AppleAccountRecord> findBySubject(String subject) {
        return repository.findByAppleSubject(subject).map(this::toRecord);
    }

    @Override
    public AppleAccountRecord save(AppleAccountRecord account) {
        AppleAccountJpaEntity entity = new AppleAccountJpaEntity();
        entity.setId(account.id());
        entity.setUserId(account.userId());
        entity.setAppleSubject(account.subject());
        entity.setEmail(account.email());
        entity.setEmailVerified(account.emailVerified());
        entity.setCreatedAt(account.createdAt());
        entity.setUpdatedAt(account.updatedAt());
        return toRecord(repository.save(entity));
    }

    private AppleAccountRecord toRecord(AppleAccountJpaEntity entity) {
        return new AppleAccountRecord(
            entity.getId(),
            entity.getUserId(),
            entity.getAppleSubject(),
            entity.getEmail(),
            entity.isEmailVerified(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
