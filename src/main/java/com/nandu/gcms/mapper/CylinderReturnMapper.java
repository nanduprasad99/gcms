package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.response.CylinderReturnResponse;
import com.nandu.gcms.entity.CylinderReturn;

public class CylinderReturnMapper {

    public static CylinderReturnResponse toResponse(CylinderReturn cylinderReturn) {

        CylinderReturnResponse response = new CylinderReturnResponse();

        response.setId(cylinderReturn.getId());
        response.setBookingId(cylinderReturn.getBooking().getId());
        response.setCylinderNumber(
                cylinderReturn.getCylinder().getCylinderNumber());
        response.setGasType(
                cylinderReturn.getCylinder().getGasType());
        response.setStatus(cylinderReturn.getStatus());
        response.setReturnedAt(cylinderReturn.getReturnedAt());
        response.setUpdatedAt(cylinderReturn.getUpdatedAt());

        return response;
    }
}
