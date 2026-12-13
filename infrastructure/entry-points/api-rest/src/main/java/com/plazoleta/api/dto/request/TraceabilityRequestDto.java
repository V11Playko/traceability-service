package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TraceabilityRequestDto {

    @NotNull(message = "Field 'idOrder' it's required")
    private Long idOrder;

    @NotNull(message = "Field 'idClient' it's required")
    private Long idClient;

    @NotBlank(message = "Field 'clientEmail' it's required")
    private String clientEmail;

    private String previousState;

    @NotBlank(message = "Field 'newState' it's required")
    private String newState;

    private Long idEmployee;

    private String employeeEmail;
}
