package be.kdg.platform.telemetry.telemetry.adapter.in;

import be.kdg.platform.telemetry.telemetry.adapter.in.mapper.TelemetryMapper;
import be.kdg.platform.telemetry.telemetry.adapter.in.request.LogMoveRequest;
import be.kdg.platform.telemetry.telemetry.adapter.in.request.StartSessionRequest;
import be.kdg.platform.telemetry.telemetry.adapter.in.response.GameSessionResponse;
import be.kdg.platform.telemetry.telemetry.adapter.in.response.MoveEventResponse;
import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.enums.ControllerType;
import be.kdg.platform.telemetry.telemetry.domain.enums.ParticipantRole;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.EvaluationData;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.MoveEventId;
import be.kdg.platform.telemetry.telemetry.port.in.LogMoveUseCase;
import be.kdg.platform.telemetry.telemetry.port.in.StartSessionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    private final StartSessionUseCase startSessionUseCase;
    private final LogMoveUseCase logMoveUseCase;
    private final TelemetryMapper mapper;

    @PostMapping("/sessions")
    public GameSessionResponse startSession(@RequestBody StartSessionRequest request) {

        List<ParticipantRef> participants =
                request.participants().stream()
                        .map(p -> new ParticipantRef(
                                p.id(),
                                p.playerId(),
                                ParticipantRole.valueOf(p.role()),
                                ControllerType.valueOf(p.controllerType())
                        ))
                        .toList();

        return mapper.toResponse(
                startSessionUseCase.startSession(
                        request.gameId(),
                        participants
                )
        );
    }

    @PostMapping("/sessions/{sessionId}/moves")
    public MoveEventResponse logMove(@PathVariable UUID sessionId,
                                     @RequestBody LogMoveRequest request) {

        ParticipantRef actor = new ParticipantRef(
                request.actor().id(),
                request.actor().playerId(),
                ParticipantRole.valueOf(request.actor().role()),
                ControllerType.valueOf(request.actor().controllerType())
        );

        EvaluationData evaluation = new EvaluationData(
                request.bestMoveJson(),
                request.searchDepth(),
                request.mctsVisits(),
                request.gameOutcome(),
                request.visitCount()
        );

        MoveEvent moveEvent = new MoveEvent(
                MoveEventId.newId(),
                request.timestamp() != null ? request.timestamp() : Instant.now(),
                request.moveNumber(),
                actor,
                request.stateHash(),
                request.gameStateBeforeJson(),
                request.actualMoveJson(),
                request.legalMovesJson(),
                request.gameStateAfterJson(),
                evaluation
        );

        MoveEvent saved =
                logMoveUseCase.logMove(new GameSessionId(sessionId), moveEvent);

        return mapper.toResponse(saved);
    }
}