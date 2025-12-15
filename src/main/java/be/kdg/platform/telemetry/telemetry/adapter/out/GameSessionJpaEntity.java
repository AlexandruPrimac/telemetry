package be.kdg.platform.telemetry.telemetry.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "telemetry_sessions", schema = "telemetry")
@Getter
@Setter
@NoArgsConstructor
public class GameSessionJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID gameId;

    @Column
    private UUID matchId;

    @Column(nullable = false)
    private Instant startedAt;

    @Column
    private Instant endedAt;

    @Column(nullable = false)
    private String status;   // GameSessionStatus.name()

    @Column(nullable = false)
    private String result;   // GameResult.name()

    // ---- Relationships ----
    @OneToMany(
            mappedBy = "session",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MoveEventJpaEntity> moves = new ArrayList<>();

    // ---- Timestamps ----
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;
}