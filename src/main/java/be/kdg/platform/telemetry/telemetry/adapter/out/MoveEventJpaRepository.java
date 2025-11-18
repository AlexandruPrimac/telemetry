package be.kdg.platform.telemetry.telemetry.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MoveEventJpaRepository extends JpaRepository<MoveEventJpaEntity, UUID> {
    List<MoveEventJpaEntity> findBySessionId(UUID sessionId);
}