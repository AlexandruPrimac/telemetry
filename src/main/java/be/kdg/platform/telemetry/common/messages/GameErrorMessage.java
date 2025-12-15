package be.kdg.platform.telemetry.common.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

/**
 * Message sent to platform.inbound queue to notify of critical game errors
 * that prevent normal game operation.
 */
public record GameErrorMessage(
        @JsonProperty("type") String type,
        @JsonProperty("gameId") UUID gameId,
        @JsonProperty("matchId") UUID matchId,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("payload") GameErrorPayload payload
) {
    public GameErrorMessage {
        if (type == null || !type.equals("GAME_ERROR")) {
            type = "GAME_ERROR";
        }
    }

    public static GameErrorMessage create(
            UUID gameId,
            UUID matchId,
            UUID sessionId,
            String errorCode,
            String errorMessage,
            String stackTrace
    ) {
        return new GameErrorMessage(
                "GAME_ERROR",
                gameId,
                matchId,
                Instant.now(),
                new GameErrorPayload(gameId, matchId, sessionId, errorCode, errorMessage, stackTrace)
        );
    }

    public record GameErrorPayload(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("matchId") UUID matchId,
            @JsonProperty("sessionId") UUID sessionId,
            @JsonProperty("errorCode") String errorCode,
            @JsonProperty("errorMessage") String errorMessage,
            @JsonProperty("stackTrace") String stackTrace
    ) {}
}
