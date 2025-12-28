package com.reservio.reservio.booking.mapper;

import org.mapstruct.*;

import com.reservio.reservio.booking.dto.BookingCreate;
import com.reservio.reservio.booking.dto.BookingGet;
import com.reservio.reservio.booking.dto.BookingRequest;
import com.reservio.reservio.booking.dto.BookingUpdate;
import com.reservio.reservio.booking.model.Booking;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BookingMapper {
    @Mapping(target = "id", ignore = true)
    Booking toEntity(BookingCreate dto);

    @Mapping(target = "id", ignore = true)
    Booking toEntityRequest(BookingRequest dto);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(BookingUpdate dto, @MappingTarget Booking entity);

    BookingGet toDto(Booking entity);
}
