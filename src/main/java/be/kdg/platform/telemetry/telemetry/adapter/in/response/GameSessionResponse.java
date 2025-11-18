package be.kdg.platform.telemetry.telemetry.adapter.in.response;

import java.util.UUID;

public record GameSessionResponse(
        UUID id,
        UUID gameId
) {}