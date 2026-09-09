package com.nandu.gcms.dto.request;

import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.GasType;

public class CylinderRequest {

    private String cylinderNumber;
    private GasType gasType;
    private CylinderStatus status;

    public CylinderRequest() {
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

    public CylinderStatus getStatus() {
        return status;
    }

    public void setStatus(CylinderStatus status) {
        this.status = status;
    }
}