package com.nexus.content.infrastructure.persistence;

import com.nexus.content.application.ContentPackRepository;
import com.nexus.content.domain.ContentPack;
import com.nexus.content.domain.ContentRating;
import com.nexus.content.domain.ContextType;
import com.nexus.content.domain.PackStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class JpaContentPackRepositoryAdapter implements ContentPackRepository {

    private final SpringDataContentPackRepository repository;

    public JpaContentPackRepositoryAdapter(SpringDataContentPackRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ContentPack> findActivePacks() {
        return repository.findByStatus(PackStatus.ACTIVE.name())
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public java.util.Optional<ContentPack> findActivePackById(UUID packId) {
        return repository.findByIdAndStatus(packId, PackStatus.ACTIVE.name()).map(this::toDomain);
    }

    private ContentPack toDomain(ContentPackJpaEntity entity) {
        return new ContentPack(
            entity.getId(),
            entity.getSlug(),
            entity.getName(),
            entity.getDescription(),
            entity.getContextTypes().stream().map(ContextType::valueOf).toList(),
            ContentRating.valueOf(entity.getContentRating()),
            entity.isPremium(),
            entity.getPriceProductId(),
            PackStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt()
        );
    }
}
