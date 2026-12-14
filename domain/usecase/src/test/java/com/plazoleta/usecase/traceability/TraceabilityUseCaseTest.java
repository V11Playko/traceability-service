package com.plazoleta.usecase.traceability;

import com.plazoleta.model.exception.TraceabilityNotFoundException;
import com.plazoleta.model.exception.TraceabilityNotFromClientException;
import com.plazoleta.model.exception.TraceabilityStorageException;
import com.plazoleta.model.traceability.OrderTime;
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

    private Traceability step(Long idOrder, LocalDateTime date, String newState, Long idEmployee, String employeeEmail) {
        Traceability traceability = new Traceability();
        traceability.setIdOrder(idOrder);
        traceability.setDate(date);
        traceability.setNewState(newState);
        traceability.setIdEmployee(idEmployee);
        traceability.setEmployeeEmail(employeeEmail);
        return traceability;
    }

    private List<Traceability> deliveredHistory(Long idOrder, LocalDateTime start, long totalSeconds, Long idEmployee) {
        return List.of(
                step(idOrder, start, "PENDIENTE", null, null),
                step(idOrder, start.plusSeconds(60), "EN_PREPARACION", idEmployee, "employee" + idEmployee + "@mail.com"),
                step(idOrder, start.plusSeconds(totalSeconds - 30), "LISTO", idEmployee, "employee" + idEmployee + "@mail.com"),
                step(idOrder, start.plusSeconds(totalSeconds), "ENTREGADO", 9L, "other@mail.com"));
    }

    @Test
    void findOrderTimes_shouldReturnTheSecondsBetweenCreationAndDeliveryAndTheEmployeeWhoTookTheOrder() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 13, 10, 0);
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(deliveredHistory(20L, start, 1260, 7L));

        List<OrderTime> result = traceabilityUseCase.findOrderTimes(List.of(20L));

        assertEquals(1, result.size());
        assertEquals(20L, result.get(0).getIdOrder());
        assertEquals(1260L, result.get(0).getDurationSeconds());
        assertEquals(7L, result.get(0).getIdEmployee());
        assertEquals("employee7@mail.com", result.get(0).getEmployeeEmail());
    }

    @Test
    void findOrderTimes_shouldOmitTheOrdersThatWereNotDelivered() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 13, 10, 0);
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(List.of(
                step(20L, start, "PENDIENTE", null, null),
                step(20L, start.plusSeconds(60), "EN_PREPARACION", 7L, "employee7@mail.com")));
        when(traceabilityGateway.findByOrderId(21L)).thenReturn(List.of(
                step(21L, start, "PENDIENTE", null, null),
                step(21L, start.plusSeconds(30), "CANCELADO", null, null)));

        assertEquals(List.of(), traceabilityUseCase.findOrderTimes(List.of(20L, 21L)));
    }

    @Test
    void findOrderTimes_shouldOmitTheOrdersWithoutTraceability() {
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(List.of());

        assertEquals(List.of(), traceabilityUseCase.findOrderTimes(List.of(20L)));
    }

    @Test
    void findOrderTimes_shouldReturnTheTimeOfEveryDeliveredOrder() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 13, 10, 0);
        when(traceabilityGateway.findByOrderId(20L)).thenReturn(deliveredHistory(20L, start, 1260, 7L));
        when(traceabilityGateway.findByOrderId(21L)).thenReturn(deliveredHistory(21L, start, 840, 8L));

        List<OrderTime> result = traceabilityUseCase.findOrderTimes(List.of(20L, 21L));

        assertEquals(2, result.size());
        assertEquals(840L, result.get(1).getDurationSeconds());
        assertEquals(8L, result.get(1).getIdEmployee());
    }

    @Test
    void findOrderTimes_shouldPropagateTheFailure_whenStorageFails() {
        when(traceabilityGateway.findByOrderId(20L)).thenThrow(new TraceabilityStorageException());

        assertThrows(TraceabilityStorageException.class, () -> traceabilityUseCase.findOrderTimes(List.of(20L)));
    }
}
