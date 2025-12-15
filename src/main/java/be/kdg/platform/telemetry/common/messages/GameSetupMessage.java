package be.kdg.platform.telemetry.common.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Message received from platform on game.{game_id}.inbound queue
 * to initialize a new game session for telemetry tracking.
 */
public record GameSetupMessage(
        @JsonProperty("type") String type,
        @JsonProperty("gameId") UUID gameId,
        @JsonProperty("matchId") UUID matchId,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("payload") GameSetupPayload payload
) {
    public record GameSetupPayload(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("matchId") UUID matchId,
            @JsonProperty("players") List<PlayerInfo> players
    ) {}

    public record PlayerInfo(
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("playerName") String playerName,
            @JsonProperty("playerType") String playerType,
            @JsonProperty("role") String role
    ) {}
}
