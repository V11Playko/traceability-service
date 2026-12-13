package com.plazoleta.api.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderTimesRequestDto {

    @NotEmpty(message = "Field 'orderIds' it's required")
    private List<Long> orderIds;
}
