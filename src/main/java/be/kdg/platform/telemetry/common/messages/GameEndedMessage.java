package be.kdg.platform.telemetry.common.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

/**
 * Message sent to platform.inbound queue to notify that a game has ended.
 * Includes final game state and outcome information.
 */
public record GameEndedMessage(
        @JsonProperty("type") String type,
        @JsonProperty("gameId") UUID gameId,
        @JsonProperty("matchId") UUID matchId,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("payload") GameEndedPayload payload
) {
    public GameEndedMessage {
        if (type == null || !type.equals("GAME_ENDED")) {
            type = "GAME_ENDED";
        }
    }

    public static GameEndedMessage create(
            UUID gameId,
            UUID matchId,
            UUID sessionId,
            String result,
            UUID winnerId,
            int totalMoves
    ) {
        return new GameEndedMessage(
                "GAME_ENDED",
                gameId,
                matchId,
                Instant.now(),
                new GameEndedPayload(gameId, matchId, sessionId, result, winnerId, totalMoves)
        );
    }

    public record GameEndedPayload(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("matchId") UUID matchId,
            @JsonProperty("sessionId") UUID sessionId,
            @JsonProperty("result") String result,
            @JsonProperty("winnerId") UUID winnerId,
            @JsonProperty("totalMoves") int totalMoves
    ) {}
}
