package com.reservio.reservio.ticket.mapper;

import com.reservio.reservio.ticket.dto.*;
import com.reservio.reservio.ticket.model.Ticket;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TicketMapper {
    @Mapping(target = "id", ignore = true)
    Ticket toEntity(TicketCreate dto);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(TicketUpdate dto, @MappingTarget Ticket entity);

    @Mapping(source = "booking.id", target = "bookingId")
    @Mapping(source = "session.id", target = "sessionId")
    TicketGet toDto(Ticket entity);

    List<TicketGet> toDtoList(List<Ticket> entities);
}
