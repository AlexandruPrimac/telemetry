package be.kdg.platform.telemetry.telemetry.domain.valueObjects;

import be.kdg.platform.telemetry.telemetry.domain.enums.ControllerType;
import be.kdg.platform.telemetry.telemetry.domain.enums.ParticipantRole;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object describing a participant in a game session.
 * Links optionally to a Platform Player via {playerId} and
 * describes the role & controller type.
 */
public record ParticipantRef(
        UUID id,
        UUID playerId,
        ParticipantRole role,
        ControllerType controllerType
) {
    public ParticipantRef {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(role, "role cannot be null");
        Objects.requireNonNull(controllerType, "controllerType cannot be null");
    }
}