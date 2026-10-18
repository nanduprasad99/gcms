
package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.CylinderReturnRequest;
import com.nandu.gcms.dto.response.CylinderReturnResponse;

import java.util.List;

public interface CylinderReturnService {

    // New: customer-based batch request; booking is optional.
    List<CylinderReturnResponse> requestReturns(
            CylinderReturnRequest request);

    // New: list return records for the logged-in staff.
    List<CylinderReturnResponse> getMyReturns();

    // Existing endpoints
    CylinderReturnResponse requestReturn(
            Long bookingId,
            CylinderReturnRequest request);

    List<CylinderReturnResponse> getReturnsByBooking(
            Long bookingId);

    CylinderReturnResponse approveReturn(Long returnId);

    CylinderReturnResponse rejectReturn(Long returnId);
}
