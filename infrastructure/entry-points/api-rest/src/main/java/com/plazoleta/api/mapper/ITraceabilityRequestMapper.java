package com.plazoleta.api.mapper;

import com.plazoleta.api.dto.request.TraceabilityRequestDto;
import com.plazoleta.model.traceability.Traceability;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityRequestMapper {

    Traceability toModel(TraceabilityRequestDto traceabilityRequestDto);
}
