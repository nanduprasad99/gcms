package com.nandu.gcms.dto.response;

import com.nandu.gcms.enums.GasType;

public class BookingCylinderResponse {

    private Long id;
    private String cylinderNumber;
    private GasType gasType;

    public BookingCylinderResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCylinderNumber() {
        return cylinderNumber;
    }

    public void setCylinderNumber(String cylinderNumber) {
        this.cylinderNumber = cylinderNumber;
    }

    public GasType getGasType() {
        return gasType;
    }

    public void setGasType(GasType gasType) {
        this.gasType = gasType;
    }
}