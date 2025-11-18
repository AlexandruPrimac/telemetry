package be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;

public record GameSessionId(UUID id) {

    public GameSessionId {
        Objects.requireNonNull(id, "id cannot be null");
    }

    public static GameSessionId newId() {
        return new GameSessionId(UUID.randomUUID());
    }
}