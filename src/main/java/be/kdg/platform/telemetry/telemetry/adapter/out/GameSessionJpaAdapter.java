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
        // Try to find existing entity first to preserve relationships (like moves)
        GameSessionJpaEntity entity = repository.findById(session.getId().id())
                .orElseGet(() -> {
                    GameSessionJpaEntity newEntity = new GameSessionJpaEntity();
                    newEntity.setId(session.getId().id());
                    newEntity.setCreatedAt(LocalDateTime.now());
                    return newEntity;
                });

        // Update fields from domain
        entity.setGameId(session.getGameId());
        entity.setMatchId(session.getMatchId());
        entity.setStartedAt(session.getStartedAt());
        entity.setEndedAt(session.getEndedAt());
        entity.setStatus(session.getStatus().name());
        entity.setResult(session.getResult().name());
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
    // Mapping helper
    // ============================

    private GameSession toDomain(GameSessionJpaEntity entity) {
        return GameSession.rehydrate(
                new GameSessionId(entity.getId()),
                entity.getGameId(),
                entity.getMatchId(),
                entity.getStartedAt(),
                entity.getEndedAt(),
                GameSessionStatus.valueOf(entity.getStatus()),
                GameResult.valueOf(entity.getResult()),
                List.of()  // we don't load players here (could be added later)
        );
    }
}