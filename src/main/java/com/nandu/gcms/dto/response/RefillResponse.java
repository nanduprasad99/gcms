package com.nandu.gcms.dto.response;

import com.nandu.gcms.enums.RefillStatus;

import java.time.LocalDateTime;
import java.util.List;

public class RefillResponse {
    private Long id;
    private Long staffId;
    private String staffName;
    private RefillStatus status;
    private List<RefillCylinderResponse> cylinders;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RefillResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public RefillStatus getStatus() {
        return status;
    }

    public void setStatus(RefillStatus status) {
        this.status = status;
    }

    public List<RefillCylinderResponse> getCylinders() {
        return cylinders;
    }

    public void setCylinders(List<RefillCylinderResponse> cylinders) {
        this.cylinders = cylinders;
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