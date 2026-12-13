package com.plazoleta.usecase.traceability;

import com.plazoleta.model.exception.TraceabilityNotFoundException;
import com.plazoleta.model.exception.TraceabilityNotFromClientException;
import com.plazoleta.model.exception.TraceabilityStorageException;
import com.plazoleta.model.traceability.Traceability;
import com.plazoleta.model.traceability.gateways.ITraceabilityGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityUseCaseTest {

    @Mock
    private ITraceabilityGateway traceabilityGateway;

    @InjectMocks
    private TraceabilityUseCase traceabilityUseCase;

    private Traceability record(Long idClient, LocalDateTime date, String newState) {
        Traceability traceability = new Traceability();
        traceability.setIdOrder(20L);
        traceability.setIdClient(idClient);
        traceability.setDate(date);
        traceability.setNewState(newState);
        return traceability;
    }

    @Test
    void register_shouldAssignIdAndDateAndSave() {
        Traceability traceability = record(5L, null, "PENDIENTE");

        Traceability result = traceabilityUseCase.register(traceability);

        assertNotNull(result.getId());
        assertNotNull(result.getDate());
        verify(traceabilityGateway).save(traceability);
    }

    @Test
    void register_shouldPropagateTheFailure_whenStorageFails() {
        Traceability traceability = record(5L, null, "PENDIENTE");
        doThrow(new TraceabilityStorageException()).when(traceabilityGateway).save(traceability);

        assertThrows(TraceabilityStorageException.class, () -> traceabilityUseCase.register(traceability));
    }

    @Test
    void findByOrder_shouldReturnTheRecordsInChronologicalOrder() {
        LocalDateTime base = LocalDateTime.of(2026, 12, 13, 10, 0);
        Traceability third = record(5L, base.plusMinutes(10), "LISTO");
        Traceability first = record(5L, base, "PENDIENTE");
        Traceability second = record(5L, base.plusMinutes(5), "EN_PREPARACION");
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(List.of(third, first, second));

        List<Traceability> result = traceabilityUseCase.findByOrder(20L, 5L);

        assertEquals(List.of(first, second, third), result);
    }

    @Test
    void findByOrder_shouldThrow_whenTheOrderBelongsToAnotherClient() {
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(List.of(record(6L, LocalDateTime.now(), "PENDIENTE")));

        assertThrows(TraceabilityNotFromClientException.class, () -> traceabilityUseCase.findByOrder(20L, 5L));
    }

    @Test
    void findByOrder_shouldThrow_whenThereAreNoRecords() {
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(List.of());

        assertThrows(TraceabilityNotFoundException.class, () -> traceabilityUseCase.findByOrder(20L, 5L));
    }
}
