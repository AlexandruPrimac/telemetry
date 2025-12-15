package be.kdg.platform.telemetry.common.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

/**
 * Message sent to platform.inbound queue to notify that the game backend
 * has successfully initialized and is ready to receive game events.
 */
public record GameReadyMessage(
        @JsonProperty("type") String type,
        @JsonProperty("gameId") UUID gameId,
        @JsonProperty("matchId") UUID matchId,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("payload") GameReadyPayload payload
) {
    public GameReadyMessage {
        if (type == null || !type.equals("GAME_READY")) {
            type = "GAME_READY";
        }
    }

    public static GameReadyMessage create(UUID gameId, UUID matchId, UUID sessionId) {
        return new GameReadyMessage(
                "GAME_READY",
                gameId,
                matchId,
                Instant.now(),
                new GameReadyPayload(gameId, matchId, sessionId, "Game session initialized successfully")
        );
    }

    public record GameReadyPayload(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("matchId") UUID matchId,
            @JsonProperty("sessionId") UUID sessionId,
            @JsonProperty("message") String message
    ) {}
}
