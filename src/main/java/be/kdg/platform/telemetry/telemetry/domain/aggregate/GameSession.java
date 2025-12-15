package be.kdg.platform.telemetry.telemetry.domain.aggregate;

import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.enums.GameResult;
import be.kdg.platform.telemetry.telemetry.domain.enums.GameSessionStatus;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root representing a single game session being tracked by telemetry.
 */
@Getter
public class GameSession {

    private final GameSessionId id;
    private final UUID gameId;                // from GameRegistry
    private final UUID matchId;               // Match ID from platform (optional)
    private final Instant startedAt;
    private Instant endedAt;
    private GameSessionStatus status;
    private GameResult result;
    private final List<ParticipantRef> players;
    private final List<MoveEvent> moves = new ArrayList<>();

    private GameSession(GameSessionId id,
                        UUID gameId,
                        UUID matchId,
                        Instant startedAt,
                        GameSessionStatus status,
                        List<ParticipantRef> players) {

        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.gameId = Objects.requireNonNull(gameId, "gameId cannot be null");
        this.matchId = matchId; // Can be null for backward compatibility
        this.startedAt = Objects.requireNonNull(startedAt, "startedAt cannot be null");
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.players = new ArrayList<>(Objects.requireNonNull(players, "players cannot be null"));
        this.result = GameResult.UNKNOWN;
    }

    /**
     * Factory method used when a new game session starts.
     */
    public static GameSession startNew(UUID gameId, List<ParticipantRef> players) {
        return startNew(gameId, null, players);
    }

    /**
     * Factory method used when a new game session starts with matchId.
     */
    public static GameSession startNew(UUID gameId, UUID matchId, List<ParticipantRef> players) {
        return new GameSession(
                GameSessionId.newId(),
                gameId,
                matchId,
                Instant.now(),
                GameSessionStatus.IN_PROGRESS,
                players
        );
    }

    /**
     * Domain behavior: register a move in this session.
     */
    public void registerMove(MoveEvent moveEvent) {
        if (status != GameSessionStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot add moves when session is not IN_PROGRESS");
        }
        moves.add(Objects.requireNonNull(moveEvent, "moveEvent cannot be null"));
    }

    /**
     * Domain behavior: mark the session as finished.
     */
    public void finish(GameResult result) {
        if (status == GameSessionStatus.FINISHED) {
            return;
        }
        this.status = GameSessionStatus.FINISHED;
        this.endedAt = Instant.now();
        this.result = Objects.requireNonNull(result, "result cannot be null");
    }

    /**
     * Expose moves as an unmodifiable list to preserve invariants.
     */
    public List<MoveEvent> getMoves() {
        return Collections.unmodifiableList(moves);
    }

    /**
     * Factory used by persistence layer to reconstruct an existing session.
     */
    public static GameSession rehydrate(
            GameSessionId id,
            UUID gameId,
            UUID matchId,
            Instant startedAt,
            Instant endedAt,
            GameSessionStatus status,
            GameResult result,
            List<ParticipantRef> players
    ) {
        GameSession session = new GameSession(
                id,
                gameId,
                matchId,
                startedAt,
                status,
                players != null ? players : List.of()
        );
        session.endedAt = endedAt;
        session.result = result != null ? result : GameResult.UNKNOWN;
        return session;
    }
}