package com.plazoleta.usecase.traceability;

import com.plazoleta.model.exception.TraceabilityNotFoundException;
import com.plazoleta.model.exception.TraceabilityNotFromClientException;
import com.plazoleta.model.traceability.Traceability;
import com.plazoleta.model.traceability.gateways.ITraceabilityGateway;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class TraceabilityUseCase {

    private final ITraceabilityGateway traceabilityGateway;

    public TraceabilityUseCase(ITraceabilityGateway traceabilityGateway) {
        this.traceabilityGateway = traceabilityGateway;
    }

    public Traceability register(Traceability traceability) {
        traceability.setId(UUID.randomUUID().toString());
        traceability.setDate(LocalDateTime.now());
        traceabilityGateway.save(traceability);
        return traceability;
    }

    public List<Traceability> findByOrder(Long idOrder, Long idClient) {
        List<Traceability> records = traceabilityGateway.findByOrderId(idOrder);
        if (records.isEmpty()) {
            throw new TraceabilityNotFoundException();
        }
        if (records.stream().anyMatch(record -> !idClient.equals(record.getIdClient()))) {
            throw new TraceabilityNotFromClientException();
        }
        return records.stream()
                .sorted(Comparator.comparing(Traceability::getDate))
                .toList();
    }
}
