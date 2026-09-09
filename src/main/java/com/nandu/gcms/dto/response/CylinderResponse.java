package com.nandu.gcms.dto.response;

import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.GasType;

import java.time.LocalDateTime;

public class CylinderResponse {

    private Long id;
    private String cylinderNumber;
    private GasType gasType;
    private CylinderStatus status;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CylinderResponse() {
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

    public CylinderStatus getStatus() {
        return status;
    }

    public void setStatus(CylinderStatus status) {
        this.status = status;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}