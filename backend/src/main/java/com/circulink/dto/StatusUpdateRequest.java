package com.circulink.dto;

import com.circulink.enums.RequestStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class StatusUpdateRequest {

    @NotNull(message = "Target status is required")
    private RequestStatus status;

    private BigDecimal actualWeightKg;

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public BigDecimal getActualWeightKg() {
        return actualWeightKg;
    }

    public void setActualWeightKg(BigDecimal actualWeightKg) {
        this.actualWeightKg = actualWeightKg;
    }
}
