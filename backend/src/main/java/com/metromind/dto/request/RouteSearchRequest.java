package com.metromind.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RouteSearchRequest {

    @NotNull(message = "Source station ID is required")
    private Integer sourceStationId;

    @NotNull(message = "Destination station ID is required")
    private Integer destinationStationId;

    private Boolean preferLessInterchanges = false;
}
