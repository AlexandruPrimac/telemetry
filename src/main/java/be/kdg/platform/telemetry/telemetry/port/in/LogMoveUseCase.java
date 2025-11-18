package be.kdg.platform.telemetry.telemetry.port.in;

import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;

public interface LogMoveUseCase {

    /**
     * Logs a move inside an existing game session.
     */
    MoveEvent logMove(GameSessionId sessionId, MoveEvent moveEvent);
}