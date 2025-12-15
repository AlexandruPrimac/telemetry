package be.kdg.platform.telemetry.common.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

/**
 * Telemetry message sent to platform.telemetry queue whenever a move is played.
 * This message provides real-time game state updates for logging and analytics.
 */
public record MovePlayedMessage(
        @JsonProperty("type") String type,
        @JsonProperty("gameId") UUID gameId,
        @JsonProperty("playerId") UUID playerId,
        @JsonProperty("matchId") UUID matchId,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("payload") MovePlayedPayload payload
) {
    public MovePlayedMessage {
        if (type == null || !type.equals("MOVE_PLAYED")) {
            type = "MOVE_PLAYED";
        }
    }

    public static MovePlayedMessage create(
            UUID gameId,
            UUID playerId,
            UUID matchId,
            Instant timestamp,
            MovePlayedPayload payload
    ) {
        return new MovePlayedMessage("MOVE_PLAYED", gameId, playerId, matchId, timestamp, payload);
    }

    public record MovePlayedPayload(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("matchId") UUID matchId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("playerName") String playerName,
            @JsonProperty("playerType") String playerType,
            @JsonProperty("column") Integer column,
            @JsonProperty("row") Integer row,
            @JsonProperty("moveNumber") int moveNumber,
            @JsonProperty("boardState") int[][] boardState
    ) {}
}
