package be.kdg.platform.telemetry.telemetry.core;

import be.kdg.platform.telemetry.telemetry.domain.aggregate.GameSession;
import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;
import be.kdg.platform.telemetry.telemetry.port.in.LogMoveUseCase;
import be.kdg.platform.telemetry.telemetry.port.in.StartSessionUseCase;
import be.kdg.platform.telemetry.telemetry.port.out.SaveGameSessionPort;
import be.kdg.platform.telemetry.telemetry.port.out.SaveMoveEventPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TelemetryUseCaseImpl implements StartSessionUseCase, LogMoveUseCase {

    private final SaveGameSessionPort saveGameSessionPort;
    private final SaveMoveEventPort saveMoveEventPort;

    @Override
    public GameSession startSession(UUID gameId, List<ParticipantRef> participants) {
        return startSession(gameId, null, participants);
    }

    @Override
    public GameSession startSession(UUID gameId, UUID matchId, List<ParticipantRef> participants) {
        GameSession session = GameSession.startNew(gameId, matchId, participants);
        return saveGameSessionPort.save(session);
    }

    @Override
    public MoveEvent logMove(GameSessionId sessionId, MoveEvent moveEvent) {
        return saveMoveEventPort.save(sessionId, moveEvent);
    }
}
