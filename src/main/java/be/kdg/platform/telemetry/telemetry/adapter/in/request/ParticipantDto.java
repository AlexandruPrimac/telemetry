package be.kdg.platform.telemetry.telemetry.adapter.in.request;

import java.util.UUID;

public record ParticipantDto(
        UUID id,
        UUID playerId,
        String role,
        String controllerType
) { }
