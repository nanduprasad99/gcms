package com.nandu.gcms.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RefillRequest {

    @NotNull(message = "Driver ID is required")
    private Long driverId;

    @NotEmpty(message = "At least one cylinder is required")
    private List<String> cylinderNumbers;

    public RefillRequest() {
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public List<String> getCylinderNumbers() {
        return cylinderNumbers;
    }

    public void setCylinderNumbers(List<String> cylinderNumbers) {
        this.cylinderNumbers = cylinderNumbers;
    }
}