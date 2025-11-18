package be.kdg.platform.telemetry.telemetry.adapter.out;

import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.enums.ControllerType;
import be.kdg.platform.telemetry.telemetry.domain.enums.ParticipantRole;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.EvaluationData;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.MoveEventId;
import be.kdg.platform.telemetry.telemetry.port.out.SaveMoveEventPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class MoveEventJpaAdapter implements SaveMoveEventPort {

    private static final Logger log =
            Logger.getLogger(MoveEventJpaAdapter.class.getName());

    private final MoveEventJpaRepository moveRepository;
    private final GameSessionJpaRepository sessionRepository;

    @Override
    public MoveEvent save(GameSessionId sessionId, MoveEvent event) {
        MoveEventJpaEntity entity = toEntity(sessionId, event);

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        entity.setUpdatedAt(LocalDateTime.now());

        MoveEventJpaEntity saved = moveRepository.save(entity);
        log.info("[Telemetry] Stored MoveEvent {" + event.getId().id() + "} in DB");

        return toDomain(saved);
    }

    @Override
    public List<MoveEvent> findBySessionId(GameSessionId sessionId) {
        return moveRepository.findBySessionId(sessionId.id())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    // ============================
    // Mapping helpers
    // ============================

    private MoveEventJpaEntity toEntity(GameSessionId sessionId, MoveEvent event) {
        MoveEventJpaEntity entity = new MoveEventJpaEntity();

        entity.setId(event.getId().id());

        // attach reference to existing session row
        GameSessionJpaEntity sessionRef = sessionRepository.getReferenceById(sessionId.id());
        entity.setSession(sessionRef);

        entity.setMoveNumber(event.getMoveNumber());

        ParticipantRef actor = event.getActor();
        entity.setActorId(actor.id());
        entity.setActorPlayerId(actor.playerId());
        entity.setActorRole(actor.role().name());
        entity.setActorControllerType(actor.controllerType().name());

        entity.setStateHash(event.getStateHash());
        entity.setGameStateBeforeJson(event.getGameStateBeforeJson());
        entity.setActualMoveJson(event.getActualMoveJson());
        entity.setLegalMovesJson(event.getLegalMovesJson());
        entity.setGameStateAfterJson(event.getGameStateAfterJson());
        entity.setTimestamp(event.getTimestamp());

        EvaluationData eval = event.getEvaluation();
        entity.setBestMoveJson(eval.bestMoveJson());
        entity.setSearchDepth(eval.searchDepth());
        entity.setMctsVisits(eval.mctsVisits());
        entity.setGameOutcome(eval.gameOutcome());
        entity.setVisitCount(eval.visitCount());

        return entity;
    }

    private MoveEvent toDomain(MoveEventJpaEntity e) {
        ParticipantRef actor = new ParticipantRef(
                e.getActorId(),
                e.getActorPlayerId(),
                ParticipantRole.valueOf(e.getActorRole()),
                ControllerType.valueOf(e.getActorControllerType())
        );

        EvaluationData eval = new EvaluationData(
                e.getBestMoveJson(),
                e.getSearchDepth(),
                e.getMctsVisits(),
                e.getGameOutcome(),
                e.getVisitCount()
        );

        return new MoveEvent(
                new MoveEventId(e.getId()),
                e.getTimestamp(),
                e.getMoveNumber(),
                actor,
                e.getStateHash(),
                e.getGameStateBeforeJson(),
                e.getActualMoveJson(),
                e.getLegalMovesJson(),
                e.getGameStateAfterJson(),
                eval
        );
    }
}