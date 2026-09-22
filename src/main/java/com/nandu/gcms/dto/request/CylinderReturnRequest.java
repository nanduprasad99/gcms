package com.nandu.gcms.dto.request;

import jakarta.validation.constraints.NotBlank;

public class CylinderReturnRequest {

    @NotBlank(message = "Cylinder number is required")
    private String cylinderNumber;

    public CylinderReturnRequest() {
    }

    public String getCylinderNumber() {
        return cylinderNumber;
    }

    public void setCylinderNumber(String cylinderNumber) {
        this.cylinderNumber = cylinderNumber;
    }
}