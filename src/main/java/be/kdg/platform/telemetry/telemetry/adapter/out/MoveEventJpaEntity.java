package be.kdg.platform.telemetry.telemetry.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "telemetry_move_events", schema = "telemetry")
@Getter
@Setter
@NoArgsConstructor
public class MoveEventJpaEntity {

    @Id
    private UUID id;

    // ---- Relationship to GameSession ----
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private GameSessionJpaEntity session;

    private int moveNumber;

    // ---- Actor ----
    private UUID actorId;
    private UUID actorPlayerId;
    private String actorRole;
    private String actorControllerType;

    // ---- Game state & move JSON ----
    @Column(nullable = false)
    private String stateHash;

    @Lob
    @Column(nullable = false)
    private String gameStateBeforeJson;

    @Lob
    @Column(nullable = false)
    private String actualMoveJson;

    @Lob
    @Column(nullable = false)
    private String legalMovesJson;

    @Lob
    @Column(nullable = false)
    private String gameStateAfterJson;

    @Column(nullable = false)
    private Instant timestamp;

    // ---- EvaluationData ----
    @Lob
    private String bestMoveJson;
    private int searchDepth;
    private int mctsVisits;
    private int gameOutcome;
    private int visitCount;

    // ---- Timestamps ----
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;
}