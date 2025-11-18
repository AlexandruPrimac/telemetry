package be.kdg.platform.telemetry.telemetry.adapter.in.mapper;

import be.kdg.platform.telemetry.telemetry.adapter.in.response.GameSessionResponse;
import be.kdg.platform.telemetry.telemetry.adapter.in.response.MoveEventResponse;
import be.kdg.platform.telemetry.telemetry.domain.aggregate.GameSession;
import be.kdg.platform.telemetry.telemetry.domain.entities.MoveEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TelemetryMapper {

    @Mapping(target = "id", expression = "java(session.getId().id())")
    @Mapping(target = "gameId", source = "gameId")
    GameSessionResponse toResponse(GameSession session);

    @Mapping(target = "id", expression = "java(event.getId().id())")
    @Mapping(target = "moveNumber", source = "moveNumber")
    MoveEventResponse toResponse(MoveEvent event);
}
