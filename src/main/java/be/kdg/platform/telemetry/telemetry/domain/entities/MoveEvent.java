package be.kdg.platform.telemetry.telemetry.domain.entities;

import be.kdg.platform.telemetry.telemetry.domain.valueObjects.EvaluationData;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.MoveEventId;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing a single move within a game session.
 *
 * Telemetry is game-agnostic, so all game-specific details are kept as JSON strings.
 */
@Getter
public class MoveEvent {

    private final MoveEventId id;
    private final Instant timestamp;
    private final int moveNumber;
    private final ParticipantRef actor;
    private final String stateHash;
    private final String gameStateBeforeJson;
    private final String actualMoveJson;
    private final String legalMovesJson;
    private final String gameStateAfterJson;
    private final EvaluationData evaluation;

    public MoveEvent(MoveEventId id,
                     Instant timestamp,
                     int moveNumber,
                     ParticipantRef actor,
                     String stateHash,
                     String gameStateBeforeJson,
                     String actualMoveJson,
                     String legalMovesJson,
                     String gameStateAfterJson,
                     EvaluationData evaluation) {

        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp cannot be null");
        this.moveNumber = moveNumber;
        this.actor = Objects.requireNonNull(actor, "actor cannot be null");
        this.stateHash = Objects.requireNonNull(stateHash, "stateHash cannot be null");
        this.gameStateBeforeJson = Objects.requireNonNull(gameStateBeforeJson, "gameStateBeforeJson cannot be null");
        this.actualMoveJson = Objects.requireNonNull(actualMoveJson, "actualMoveJson cannot be null");
        this.legalMovesJson = Objects.requireNonNull(legalMovesJson, "legalMovesJson cannot be null");
        this.gameStateAfterJson = Objects.requireNonNull(gameStateAfterJson, "gameStateAfterJson cannot be null");
        this.evaluation = Objects.requireNonNull(evaluation, "evaluation cannot be null");

        if (moveNumber <= 0) {
            throw new IllegalArgumentException("moveNumber must be positive");
        }
    }
}