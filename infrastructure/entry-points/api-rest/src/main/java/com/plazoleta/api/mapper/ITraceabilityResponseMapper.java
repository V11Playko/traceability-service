package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.response.TraceabilityResponseDto;
import com.plazoleta.model.traceability.Traceability;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityResponseMapper {

    TraceabilityResponseDto toResponse(Traceability traceability);
}
