package be.kdg.platform.telemetry.telemetry.adapter.in.consumer;

import be.kdg.platform.telemetry.common.config.RabbitMQConfig;
import be.kdg.platform.telemetry.common.messages.GameEndedMessage;
import be.kdg.platform.telemetry.common.messages.GameReadyMessage;
import be.kdg.platform.telemetry.common.messages.MovePlayedMessage;
import be.kdg.platform.telemetry.telemetry.domain.aggregate.GameSession;
import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import be.kdg.platform.telemetry.telemetry.domain.enums.ControllerType;
import be.kdg.platform.telemetry.telemetry.domain.enums.GameResult;
import be.kdg.platform.telemetry.telemetry.domain.enums.GameSessionStatus;
import be.kdg.platform.telemetry.telemetry.domain.enums.ParticipantRole;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.EvaluationData;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ParticipantRef;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.GameSessionId;
import be.kdg.platform.telemetry.telemetry.domain.valueObjects.ids.MoveEventId;
import be.kdg.platform.telemetry.telemetry.port.in.LogMoveUseCase;
import be.kdg.platform.telemetry.telemetry.port.in.StartSessionUseCase;
import be.kdg.platform.telemetry.telemetry.port.out.SaveGameSessionPort;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Consumes telemetry events from game backends and logs them to the database.
 * This service is a passive listener that records all game events for analytics.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TelemetryEventConsumer {

    private final StartSessionUseCase startSessionUseCase;
    private final LogMoveUseCase logMoveUseCase;
    private final SaveGameSessionPort saveGameSessionPort;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * Listens to platform.telemetry queue for GAME_STARTED, MOVE_PLAYED, GAME_COMPLETED messages.
     * Routes to appropriate handler based on message type.
     */
    @RabbitListener(queues = RabbitMQConfig.TELEMETRY_QUEUE)
    public void handlePlatformTelemetry(org.springframework.amqp.core.Message message) {
        try {
            // Get message body as string
            String messageJson = new String(message.getBody());

            // Parse the message to determine type
            JsonNode rootNode = objectMapper.readTree(messageJson);
            String messageType = rootNode.get("type").asText();

            log.info("Received message on platform.telemetry: type={}", messageType);

            switch (messageType) {
                case "GAME_STARTED" -> {
                    GameReadyMessage msg = objectMapper.readValue(messageJson, GameReadyMessage.class);
                    handleGameStarted(msg);
                }
                case "MOVE_PLAYED" -> {
                    MovePlayedMessage msg = objectMapper.readValue(messageJson, MovePlayedMessage.class);
                    handleMovePlayed(msg);
                }
                case "GAME_COMPLETED" -> {
                    GameEndedMessage msg = objectMapper.readValue(messageJson, GameEndedMessage.class);
                    handleGameCompleted(msg);
                }
                default -> log.warn("Unknown message type on platform.telemetry: {}", messageType);
            }

        } catch (Exception e) {
            log.error("Failed to process platform.telemetry message: {}", e.getMessage(), e);
        }
    }

    /**
     * Handles GAME_STARTED messages - creates a new game session in the database.
     */
    private void handleGameStarted(GameReadyMessage message) {
        try {
            log.info("Processing GAME_STARTED: gameId={}, matchId={}, sessionId={}",
                    message.gameId(), message.matchId(), message.payload().sessionId());

            // Create participants list (we'll need to expand this based on your needs)
            // For now, creating empty list as we don't have player info in GAME_STARTED message
            List<ParticipantRef> participants = List.of();

            // Start a new game session
            GameSession session = startSessionUseCase.startSession(
                    message.gameId(),
                    message.matchId(),
                    participants
            );

            log.info("✅ Logged GAME_STARTED to database: sessionId={}", session.getId());

        } catch (Exception e) {
            log.error("Failed to process GAME_STARTED message for game {}: {}",
                    message.gameId(), e.getMessage(), e);
        }
    }

    /**
     * Handles MOVE_PLAYED messages - logs a move to the database.
     */
    private void handleMovePlayed(MovePlayedMessage message) {
        try {
            log.info("Received MOVE_PLAYED: gameId={}, matchId={}, moveNumber={}",
                    message.gameId(), message.matchId(), message.payload().moveNumber());

            // Ensure session exists (create if first move)
            GameSessionId sessionId = new GameSessionId(message.matchId());
            ensureSessionExists(message.gameId(), message.matchId());

            // Convert message to domain MoveEvent
            MoveEvent moveEvent = convertToMoveEvent(message);

            // Log the move
            logMoveUseCase.logMove(sessionId, moveEvent);

            log.info("✅ Logged MOVE_PLAYED to database: moveNumber={}", message.payload().moveNumber());

        } catch (Exception e) {
            log.error("Failed to process MOVE_PLAYED message for game {}: {}",
                    message.gameId(), e.getMessage(), e);
        }
    }

    /**
     * Handles GAME_COMPLETED messages - marks the game session as finished in the database.
     */
    private void handleGameCompleted(GameEndedMessage message) {
        try {
            log.info("Processing GAME_COMPLETED: gameId={}, matchId={}, result={}",
                    message.gameId(), message.matchId(), message.payload().result());

            // Find the session by matchId
            GameSessionId sessionId = new GameSessionId(message.matchId());
            var sessionOpt = saveGameSessionPort.findById(sessionId);

            if (sessionOpt.isEmpty()) {
                log.warn("Session not found for matchId: {}, creating it now", message.matchId());
                ensureSessionExists(message.gameId(), message.matchId());
                sessionOpt = saveGameSessionPort.findById(sessionId);
            }

            // Finish the session with the result
            GameSession session = sessionOpt.get();
            GameResult result = mapGameResult(message.payload().result());
            session.finish(result);

            // Save the updated session
            saveGameSessionPort.save(session);

            log.info("✅ Logged GAME_COMPLETED to database: sessionId={}, result={}",
                    session.getId(), result);

        } catch (Exception e) {
            log.error("Failed to process GAME_COMPLETED message for game {}: {}",
                    message.gameId(), e.getMessage(), e);
        }
    }

    /**
     * Maps the result string from message to GameResult enum.
     */
    private GameResult mapGameResult(String result) {
        if (result == null) {
            return GameResult.UNKNOWN;
        }

        return switch (result.toUpperCase()) {
            case "WIN", "PLAYER1_WIN", "PLAYER_1_WIN" -> GameResult.PLAYER1_WIN;
            case "LOSS", "PLAYER2_WIN", "PLAYER_2_WIN" -> GameResult.PLAYER2_WIN;
            case "DRAW", "TIE", "STALEMATE" -> GameResult.DRAW;
            default -> {
                log.warn("Unknown result '{}', defaulting to UNKNOWN", result);
                yield GameResult.UNKNOWN;
            }
        };
    }

    /**
     * Ensures a game session exists for the given matchId.
     * Creates a new session if it doesn't exist (first move of the game).
     */
    private void ensureSessionExists(UUID gameId, UUID matchId) {
        try {
            GameSessionId sessionId = new GameSessionId(matchId);

            // Check if session already exists
            var existingSession = saveGameSessionPort.findById(sessionId);

            if (existingSession.isEmpty()) {
                // Create new session with matchId as the session ID
                // We need to manually create the session with the correct ID
                GameSession session = GameSession.rehydrate(
                        sessionId,
                        gameId,
                        matchId,
                        Instant.now(),
                        null,
                        GameSessionStatus.IN_PROGRESS,
                        GameResult.UNKNOWN,
                        List.of()
                );
                saveGameSessionPort.save(session);
                log.info("Created new session with ID: {} for matchId: {}", sessionId, matchId);
            } else {
                log.debug("Session already exists for matchId: {}", matchId);
            }

        } catch (Exception e) {
            log.error("Failed to ensure session exists for matchId {}: {}", matchId, e.getMessage(), e);
            throw new RuntimeException("Failed to ensure session exists", e);
        }
    }

    /**
     * Converts MovePlayedMessage to domain MoveEvent
     */
    private MoveEvent convertToMoveEvent(MovePlayedMessage message) {
        try {
            MovePlayedMessage.MovePlayedPayload payload = message.payload();

            // Create participant ref for the actor
            // Generate a UUID if playerId is null
            UUID actorId = payload.playerId() != null ? payload.playerId() : UUID.randomUUID();

            ParticipantRef actor = new ParticipantRef(
                    actorId,
                    payload.playerId(), // Can be null
                    determineRole(payload.moveNumber()), // Alternate between players
                    mapControllerType(payload.playerType())
            );

            // Convert board state to JSON
            String gameStateAfterJson = objectMapper.writeValueAsString(payload.boardState());

            // Convert move (column, row) to JSON
            String actualMoveJson = objectMapper.writeValueAsString(
                    new Move(payload.column(), payload.row())
            );

            // Create evaluation data (empty/default values - not provided in MOVE_PLAYED message)
            EvaluationData evaluation = new EvaluationData(
                    "{}", 0, 0, 0, 0
            );

            // Ensure moveNumber is positive (domain rule requires > 0)
            int moveNumber = payload.moveNumber();
            if (moveNumber <= 0) {
                log.warn("Invalid moveNumber {} in message, adjusting to 1", moveNumber);
                moveNumber = 1;
            }

            return new MoveEvent(
                    MoveEventId.newId(),
                    message.timestamp(),
                    moveNumber,
                    actor,
                    "state-hash-" + moveNumber, // Generate or receive state hash
                    "{}", // gameStateBeforeJson - not provided in message
                    actualMoveJson,
                    "[]", // legalMovesJson - not provided in message
                    gameStateAfterJson,
                    evaluation
            );

        } catch (Exception e) {
            log.error("Failed to convert MovePlayedMessage to MoveEvent: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to convert message", e);
        }
    }

    /**
     * Helper to determine player role based on move number (odd = PLAYER1, even = PLAYER2)
     */
    private ParticipantRole determineRole(int moveNumber) {
        return moveNumber % 2 == 1 ? ParticipantRole.PLAYER1 : ParticipantRole.PLAYER2;
    }

    /**
     * Maps message playerType string to ControllerType enum.
     * Handles variations like "AI" -> AI_AGENT
     */
    private ControllerType mapControllerType(String playerType) {
        if (playerType == null) {
            return ControllerType.SYSTEM;
        }

        return switch (playerType.toUpperCase()) {
            case "AI", "AI_AGENT" -> ControllerType.AI_AGENT;
            case "HUMAN" -> ControllerType.HUMAN;
            case "SYSTEM" -> ControllerType.SYSTEM;
            default -> {
                log.warn("Unknown playerType '{}', defaulting to SYSTEM", playerType);
                yield ControllerType.SYSTEM;
            }
        };
    }

    /**
     * Simple record for move JSON serialization
     */
    private record Move(Integer column, Integer row) {}
}
