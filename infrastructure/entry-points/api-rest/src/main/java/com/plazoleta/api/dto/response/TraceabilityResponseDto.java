package com.plazoleta.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TraceabilityResponseDto {

    private String id;
    private Long idOrder;
    private Long idClient;
    private String clientEmail;
    private LocalDateTime date;
    private String previousState;
    private String newState;
    private Long idEmployee;
    private String employeeEmail;
}
