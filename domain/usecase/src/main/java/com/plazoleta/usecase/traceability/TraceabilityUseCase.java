package com.plazoleta.usecase.traceability;

import com.plazoleta.model.exception.TraceabilityNotFoundException;
import com.plazoleta.model.exception.TraceabilityNotFromClientException;
import com.plazoleta.model.traceability.OrderState;
import com.plazoleta.model.traceability.OrderTime;
import com.plazoleta.model.traceability.Traceability;
import com.plazoleta.model.traceability.gateways.ITraceabilityGateway;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

    public List<OrderTime> findOrderTimes(List<Long> idOrders) {
        List<OrderTime> orderTimes = new ArrayList<>();
        for (Long idOrder : idOrders) {
            List<Traceability> records = traceabilityGateway.findByOrderId(idOrder);
            Optional<Traceability> created = findByNewState(records, OrderState.PENDIENTE);
            Optional<Traceability> delivered = findByNewState(records, OrderState.ENTREGADO);
            if (created.isEmpty() || delivered.isEmpty()) {
                continue;
            }
            Optional<Traceability> assigned = findByNewState(records, OrderState.EN_PREPARACION);
            long durationSeconds = Duration.between(created.get().getDate(), delivered.get().getDate()).getSeconds();
            orderTimes.add(new OrderTime(idOrder, durationSeconds,
                    assigned.map(Traceability::getIdEmployee).orElse(null),
                    assigned.map(Traceability::getEmployeeEmail).orElse(null)));
        }
        return orderTimes;
    }

    private Optional<Traceability> findByNewState(List<Traceability> records, OrderState state) {
        return records.stream()
                .filter(record -> state.name().equals(record.getNewState()))
                .findFirst();
    }
}
