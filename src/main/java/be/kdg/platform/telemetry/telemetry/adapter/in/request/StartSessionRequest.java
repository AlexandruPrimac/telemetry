package be.kdg.platform.telemetry.telemetry.adapter.in.request;

import java.util.List;
import java.util.UUID;

public record StartSessionRequest(
        UUID gameId,
        List<ParticipantDto> participants
) { }