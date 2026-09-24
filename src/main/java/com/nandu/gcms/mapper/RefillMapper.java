package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.response.RefillCylinderResponse;
import com.nandu.gcms.dto.response.RefillResponse;
import com.nandu.gcms.entity.Refill;
import com.nandu.gcms.entity.RefillCylinder;

import java.util.List;
import java.util.stream.Collectors;

public class RefillMapper {

    private RefillMapper() {
    }

    public static RefillResponse toResponse(
            Refill refill,
            List<RefillCylinder> refillCylinders) {

        RefillResponse response = new RefillResponse();

        response.setId(refill.getId());

        if (refill.getStaff() != null) {
            response.setStaffId(refill.getStaff().getId());
            response.setStaffName(refill.getStaff().getUsername());
        }

        response.setStatus(refill.getStatus());
        response.setCreatedAt(refill.getCreatedAt());
        response.setUpdatedAt(refill.getUpdatedAt());

        List<RefillCylinderResponse> cylinders =
                refillCylinders.stream()
                        .map(refillCylinder -> {

                            RefillCylinderResponse cylinderResponse =
                                    new RefillCylinderResponse();

                            cylinderResponse.setId(
                                    refillCylinder.getId());

                            cylinderResponse.setCylinderId(
                                    refillCylinder.getCylinder().getId());

                            cylinderResponse.setCylinderNumber(
                                    refillCylinder.getCylinder()
                                            .getCylinderNumber());

                            cylinderResponse.setGasType(
                                    refillCylinder.getCylinder()
                                            .getGasType());

                            return cylinderResponse;
                        })
                        .collect(Collectors.toList());

        response.setCylinders(cylinders);

        return response;
    }
}