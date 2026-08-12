package com.nexus.content.infrastructure.persistence;

import com.nexus.content.application.PackPromptRepository;
import com.nexus.content.application.PromptRepository;
import com.nexus.content.domain.ContentCategory;
import com.nexus.content.domain.ContentRating;
import com.nexus.content.domain.PackPrompt;
import com.nexus.content.domain.Prompt;
import com.nexus.content.domain.PromptStatus;
import com.nexus.content.domain.PromptType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPromptRepositoryAdapter implements PromptRepository, PackPromptRepository {

    private final SpringDataPromptRepository promptRepository;
    private final SpringDataPackPromptRepository packPromptRepository;

    public JpaPromptRepositoryAdapter(
        SpringDataPromptRepository promptRepository,
        SpringDataPackPromptRepository packPromptRepository
    ) {
        this.promptRepository = promptRepository;
        this.packPromptRepository = packPromptRepository;
    }

    @Override
    public Optional<Prompt> findActiveById(UUID promptId) {
        return promptRepository.findByIdAndStatus(promptId, PromptStatus.ACTIVE.name()).map(this::toPrompt);
    }

    @Override
    public List<Prompt> findActiveByPackIdOrdered(UUID packId) {
        return packPromptRepository.findByPackIdOrderByPositionAsc(packId)
            .stream()
            .map(PackPromptJpaEntity::getPromptId)
            .map(promptId -> promptRepository.findByIdAndStatus(promptId, PromptStatus.ACTIVE.name()))
            .flatMap(Optional::stream)
            .map(this::toPrompt)
            .toList();
    }

    @Override
    public List<PackPrompt> findByPackIdOrdered(UUID packId) {
        return packPromptRepository.findByPackIdOrderByPositionAsc(packId)
            .stream()
            .map(entity -> new PackPrompt(entity.getPackId(), entity.getPromptId(), entity.getPosition(), entity.getWeight()))
            .toList();
    }

    private Prompt toPrompt(PromptJpaEntity entity) {
        return new Prompt(
            entity.getId(),
            PromptType.valueOf(entity.getType()),
            ContentCategory.valueOf(entity.getCategory()),
            entity.getText(),
            entity.isAdultOnly(),
            entity.getMinParticipants(),
            entity.getMaxParticipants(),
            ContentRating.valueOf(entity.getContentRating()),
            entity.getMetadata(),
            PromptStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt()
        );
    }
}
