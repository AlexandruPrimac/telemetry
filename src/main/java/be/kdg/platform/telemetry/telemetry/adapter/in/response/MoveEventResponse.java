package be.kdg.platform.telemetry.telemetry.adapter.in.response;

import java.util.UUID;

public record MoveEventResponse(
        UUID id,
        int moveNumber
) {}
