package be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids;

import java.util.Objects;
import java.util.UUID;


public record MoveEventId(UUID id) {

    public MoveEventId {
        Objects.requireNonNull(id, "id cannot be null");
    }

    public static MoveEventId newId() {
        return new MoveEventId(UUID.randomUUID());
    }
}