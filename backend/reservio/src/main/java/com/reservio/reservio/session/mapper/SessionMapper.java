package com.reservio.reservio.session.mapper;


import com.reservio.reservio.session.dto.*;
import com.reservio.reservio.session.model.Session;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SessionMapper {
    
    // Используем только поля — Offering остаётся как есть (entity)
    @Mapping(target = "id", ignore = true)
    Session toEntity(SessionCreate dto);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(SessionUpdate dto, @MappingTarget Session entity);

    SessionGet toDto(Session entity);

    List<SessionGet> toDtoList(List<Session> entities);
}
