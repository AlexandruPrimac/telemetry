package be.kdg.platform.telemetry.telemetry.port.out;

import be.kdg.platform.telemetry.telemetry.domain.aggregate.GameSession;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;

import java.util.Optional;

public interface SaveGameSessionPort {
    GameSession save(GameSession session);
    Optional<GameSession> findById(GameSessionId id);
}
