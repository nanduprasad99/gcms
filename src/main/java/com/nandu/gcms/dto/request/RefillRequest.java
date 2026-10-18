package com.nandu.gcms.dto.request;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class RefillRequest {

    @NotEmpty(message = "At least one cylinder number is required")
    private List<String> cylinderNumbers;

    public RefillRequest() {
    }

    public List<String> getCylinderNumbers() {
        return cylinderNumbers;
    }

    public void setCylinderNumbers(List<String> cylinderNumbers) {
        this.cylinderNumbers = cylinderNumbers;
    }
}