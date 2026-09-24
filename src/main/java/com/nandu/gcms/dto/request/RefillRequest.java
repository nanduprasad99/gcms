package com.nandu.gcms.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RefillRequest {

    @NotNull(message = "Staff ID is required")
    private Long staffId;

    @NotEmpty(message = "At least one cylinder number is required")
    private List<String> cylinderNumbers;

    public RefillRequest() {
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public List<String> getCylinderNumbers() {
        return cylinderNumbers;
    }

    public void setCylinderNumbers(List<String> cylinderNumbers) {
        this.cylinderNumbers = cylinderNumbers;
    }
}