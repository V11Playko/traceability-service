package com.plazoleta.dynamorepository.mapper;

import com.plazoleta.dynamorepository.TraceabilityItem;
import com.plazoleta.model.traceability.Traceability;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityItemMapper {

    // Sort key: "<ISO date-time>#<id>" (see TraceabilityItem).
    @Mapping(target = "dateId", expression = "java(traceability.getDate() + \"#\" + traceability.getId())")
    TraceabilityItem toItem(Traceability traceability);

    Traceability toModel(TraceabilityItem traceabilityItem);
}
