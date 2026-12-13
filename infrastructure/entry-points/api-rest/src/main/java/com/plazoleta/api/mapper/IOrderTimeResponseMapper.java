package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.OrderTimeResponseDto;
import com.plazoleta.model.traceability.OrderTime;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderTimeResponseMapper {

    OrderTimeResponseDto toResponse(OrderTime orderTime);
}
