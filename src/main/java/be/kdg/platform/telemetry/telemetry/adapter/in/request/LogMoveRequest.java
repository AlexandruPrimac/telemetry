package be.kdg.platform.telemetry.telemetry.adapter.in.request;

import java.time.Instant;
import java.util.UUID;

public record LogMoveRequest(
        int moveNumber,
        ParticipantDto actor,

        String stateHash,
        String gameStateBeforeJson,
        String actualMoveJson,
        String legalMovesJson,
        String gameStateAfterJson,

        Instant timestamp,

        String bestMoveJson,
        int searchDepth,
        int mctsVisits,
        int gameOutcome,
        int visitCount
) { }
