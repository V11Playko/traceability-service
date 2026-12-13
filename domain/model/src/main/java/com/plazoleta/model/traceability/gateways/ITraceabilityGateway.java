package com.plazoleta.model.traceability.gateways;

import com.plazoleta.model.traceability.Traceability;

import java.util.List;

public interface ITraceabilityGateway {

    void save(Traceability traceability);

    List<Traceability> findByOrderId(Long idOrder);
}
