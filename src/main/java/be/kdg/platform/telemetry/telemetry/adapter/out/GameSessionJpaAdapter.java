package be.kdg.platform.telemetry.telemetry.adapter.out;

import be.kdg.platform.telemetry.telemetry.domain.aggregate.GameSession;
import be.kdg.platform.telemetry.telemetry.domain.enums.GameResult;
import be.kdg.platform.telemetry.telemetry.domain.enums.GameSessionStatus;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;
import be.kdg.platform.telemetry.telemetry.port.out.SaveGameSessionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class GameSessionJpaAdapter implements SaveGameSessionPort {

    private static final Logger log =
            Logger.getLogger(GameSessionJpaAdapter.class.getName());

    private final GameSessionJpaRepository repository;

    @Override
    public GameSession save(GameSession session) {
        GameSessionJpaEntity entity = toEntity(session);

        // timestamps
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        entity.setUpdatedAt(LocalDateTime.now());

        GameSessionJpaEntity saved = repository.save(entity);
        log.info("[Telemetry] Stored/updated GameSession {" + session.getId().id() + "} in DB");

        return toDomain(saved);
    }

    @Override
    public Optional<GameSession> findById(GameSessionId id) {
        return repository.findById(id.id())
                .map(this::toDomain);
    }

    // ============================
    // Mapping helpers
    // ============================

    private GameSessionJpaEntity toEntity(GameSession session) {
        GameSessionJpaEntity entity = new GameSessionJpaEntity();

        entity.setId(session.getId().id());
        entity.setGameId(session.getGameId());
        entity.setStartedAt(session.getStartedAt());
        entity.setEndedAt(session.getEndedAt());
        entity.setStatus(session.getStatus().name());
        entity.setResult(session.getResult().name());

        // createdAt / updatedAt maintained in save()
        return entity;
    }

    private GameSession toDomain(GameSessionJpaEntity entity) {
        return GameSession.rehydrate(
                new GameSessionId(entity.getId()),
                entity.getGameId(),
                entity.getStartedAt(),
                entity.getEndedAt(),
                GameSessionStatus.valueOf(entity.getStatus()),
                GameResult.valueOf(entity.getResult()),
                List.of()  // we don't load players here (could be added later)
        );
    }
}