package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.response.RefillCylinderResponse;
import com.nandu.gcms.dto.response.RefillResponse;
import com.nandu.gcms.entity.Refill;
import com.nandu.gcms.entity.RefillCylinder;

import java.util.List;

public class RefillMapper {

    public static RefillResponse toResponse(
            Refill refill,
            List<RefillCylinder> refillCylinders) {

        RefillResponse response = new RefillResponse();

        response.setId(refill.getId());

        if (refill.getDriver() != null) {
            response.setDriverId(refill.getDriver().getId());
            response.setDriverName(
                    refill.getDriver().getDriverName());
        }

        response.setStatus(refill.getStatus());
        response.setCreatedAt(refill.getCreatedAt());
        response.setUpdatedAt(refill.getUpdatedAt());

        List<RefillCylinderResponse> cylinders =
                refillCylinders.stream()
                        .map(RefillMapper::toCylinderResponse)
                        .toList();

        response.setCylinders(cylinders);

        return response;
    }

    private static RefillCylinderResponse toCylinderResponse(
            RefillCylinder refillCylinder) {

        RefillCylinderResponse response =
                new RefillCylinderResponse();

        response.setId(refillCylinder.getId());

        response.setCylinderId(
                refillCylinder.getCylinder().getId());

        response.setCylinderNumber(
                refillCylinder.getCylinder().getCylinderNumber());

        response.setGasType(
                refillCylinder.getCylinder().getGasType());

        return response;
    }
}