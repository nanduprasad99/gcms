package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.CylinderReturnRequest;
import com.nandu.gcms.dto.response.CylinderReturnResponse;

import java.util.List;

public interface CylinderReturnService {

    CylinderReturnResponse requestReturn(
            Long bookingId,
            CylinderReturnRequest request);

    List<CylinderReturnResponse> getReturnsByBooking(
            Long bookingId);

    CylinderReturnResponse approveReturn(
            Long returnId);

    CylinderReturnResponse rejectReturn(
            Long returnId);
}