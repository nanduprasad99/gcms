package com.nandu.gcms.dto.response;

public class DashboardResponse {

    private long totalCustomers;
    private long activeCustomers;

    private long totalCylinders;
    private long cylindersInStock;
    private long assignedCylinders;
    private long cylindersWithCustomers;

    private long totalBookings;
    private long pendingBookings;
    private long deliveredBookings;

    private long pendingReturns;
    private long approvedReturns;

    public DashboardResponse() {
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getActiveCustomers() {
        return activeCustomers;
    }

    public void setActiveCustomers(long activeCustomers) {
        this.activeCustomers = activeCustomers;
    }

    public long getTotalCylinders() {
        return totalCylinders;
    }

    public void setTotalCylinders(long totalCylinders) {
        this.totalCylinders = totalCylinders;
    }

    public long getCylindersInStock() {
        return cylindersInStock;
    }

    public void setCylindersInStock(long cylindersInStock) {
        this.cylindersInStock = cylindersInStock;
    }

    public long getAssignedCylinders() {
        return assignedCylinders;
    }

    public void setAssignedCylinders(long assignedCylinders) {
        this.assignedCylinders = assignedCylinders;
    }

    public long getCylindersWithCustomers() {
        return cylindersWithCustomers;
    }

    public void setCylindersWithCustomers(long cylindersWithCustomers) {
        this.cylindersWithCustomers = cylindersWithCustomers;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(long totalBookings) {
        this.totalBookings = totalBookings;
    }

    public long getPendingBookings() {
        return pendingBookings;
    }

    public void setPendingBookings(long pendingBookings) {
        this.pendingBookings = pendingBookings;
    }

    public long getDeliveredBookings() {
        return deliveredBookings;
    }

    public void setDeliveredBookings(long deliveredBookings) {
        this.deliveredBookings = deliveredBookings;
    }

    public long getPendingReturns() {
        return pendingReturns;
    }

    public void setPendingReturns(long pendingReturns) {
        this.pendingReturns = pendingReturns;
    }

    public long getApprovedReturns() {
        return approvedReturns;
    }

    public void setApprovedReturns(long approvedReturns) {
        this.approvedReturns = approvedReturns;
    }
}