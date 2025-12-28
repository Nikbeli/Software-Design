package com.reservio.reservio.offering.mapper;

import org.mapstruct.*;

import com.reservio.reservio.offering.dto.OfferingCreate;
import com.reservio.reservio.offering.dto.OfferingGet;
import com.reservio.reservio.offering.model.Offering;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OfferingMapper {

    OfferingGet toDto(Offering offering);

    Offering offeringGet(OfferingGet offeringGet);

    Offering toEntity(OfferingCreate offeringCreate);

    List<OfferingGet> toListOfferingGet(List<Offering> offerings);
}
