package be.kdg.platform.telemetry.telemetry.port.out;

import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;

import java.util.List;

public interface SaveMoveEventPort {
    MoveEvent save(GameSessionId sessionId, MoveEvent event);
    List<MoveEvent> findBySessionId(GameSessionId sessionId);
}