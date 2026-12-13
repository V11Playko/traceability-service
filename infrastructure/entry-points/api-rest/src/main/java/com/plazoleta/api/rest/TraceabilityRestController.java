package com.plazoleta.api.rest;

import com.plazoleta.api.dto.request.OrderTimesRequestDto;
import com.plazoleta.api.dto.request.TraceabilityRequestDto;
import com.plazoleta.api.dto.response.OrderTimeResponseDto;
import com.plazoleta.api.dto.response.TraceabilityResponseDto;
import com.plazoleta.api.mapper.IOrderTimeResponseMapper;
import com.plazoleta.api.mapper.ITraceabilityRequestMapper;
import com.plazoleta.api.mapper.ITraceabilityResponseMapper;
import com.plazoleta.usecase.traceability.TraceabilityUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.plazoleta.api.config.Constants.RESPONSE_MESSAGE_KEY;
import static com.plazoleta.api.config.Constants.TRACEABILITY_REGISTERED_MESSAGE;

@RestController
@RequestMapping("/api/v1/traceability")
@RequiredArgsConstructor
public class TraceabilityRestController {

    private final TraceabilityUseCase traceabilityUseCase;
    private final ITraceabilityRequestMapper traceabilityRequestMapper;
    private final ITraceabilityResponseMapper traceabilityResponseMapper;
    private final IOrderTimeResponseMapper orderTimeResponseMapper;

    @Operation(summary = "Register an order state change")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Change registered", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "503", description = "Storage unavailable", content = @Content)
    })
    @PostMapping("")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody TraceabilityRequestDto request) {
        traceabilityUseCase.register(traceabilityRequestMapper.toModel(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Collections.singletonMap(RESPONSE_MESSAGE_KEY, TRACEABILITY_REGISTERED_MESSAGE));
    }

    @Operation(summary = "List, in chronological order, the state changes of an order of the authenticated client")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Changes returned", content = @Content),
            @ApiResponse(responseCode = "403", description = "Order belongs to another client", content = @Content),
            @ApiResponse(responseCode = "404", description = "No traceability for this order", content = @Content),
            @ApiResponse(responseCode = "503", description = "Storage unavailable", content = @Content)
    })
    @GetMapping("/orders/{idOrder}")
    public ResponseEntity<List<TraceabilityResponseDto>> findByOrder(@PathVariable("idOrder") Long idOrder,
                                                                     Authentication authentication) {
        Long idClient = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(traceabilityUseCase.findByOrder(idOrder, idClient).stream()
                .map(traceabilityResponseMapper::toResponse)
                .toList());
    }

    @Operation(summary = "Time between creation and delivery of each delivered order of the list")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Times returned. Orders without a complete history are omitted",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "503", description = "Storage unavailable", content = @Content)
    })
    @PostMapping("/orders/times")
    public ResponseEntity<List<OrderTimeResponseDto>> findOrderTimes(@Valid @RequestBody OrderTimesRequestDto request) {
        return ResponseEntity.ok(traceabilityUseCase.findOrderTimes(request.getOrderIds()).stream()
                .map(orderTimeResponseMapper::toResponse)
                .toList());
    }
}
