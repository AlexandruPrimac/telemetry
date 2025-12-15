package be.kdg.platform.telemetry.telemetry.port.in;

import be.kdg.platform.telemetry.telemetry.domain.aggregate.GameSession;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;

import java.util.List;
import java.util.UUID;

public interface StartSessionUseCase {

    /**
     * Starts a new game session for the given game and participants.
     */
    GameSession startSession(UUID gameId, List<ParticipantRef> participants);

    /**
     * Starts a new game session for the given game, match, and participants.
     */
    GameSession startSession(UUID gameId, UUID matchId, List<ParticipantRef> participants);
}