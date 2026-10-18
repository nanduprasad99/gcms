
package com.nandu.gcms.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CylinderReturnRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    // Optional: can be null when return is not tied
    // to a specific booking.
    private Long bookingId;

    @NotEmpty(message = "At least one cylinder number is required")
    private List<String> cylinderNumbers;

    public CylinderReturnRequest() {
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public List<String> getCylinderNumbers() {
        return cylinderNumbers;
    }

    public void setCylinderNumbers(List<String> cylinderNumbers) {
        this.cylinderNumbers = cylinderNumbers;
    }
}
