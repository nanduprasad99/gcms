package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.request.CylinderRequest;
import com.nandu.gcms.dto.response.CylinderResponse;
import com.nandu.gcms.entity.Cylinder;

public class CylinderMapper {

    private CylinderMapper() {
    }

    public static Cylinder toEntity(CylinderRequest request) {

        Cylinder cylinder = new Cylinder();

        cylinder.setCylinderNumber(request.getCylinderNumber());
        cylinder.setGasType(request.getGasType());
        cylinder.setStatus(request.getStatus());   // <-- Missing ayye chance undi

        return cylinder;
    }

    public static CylinderResponse toResponse(Cylinder cylinder) {

        CylinderResponse response = new CylinderResponse();

        response.setId(cylinder.getId());
        response.setCylinderNumber(cylinder.getCylinderNumber());
        response.setGasType(cylinder.getGasType());
        response.setStatus(cylinder.getStatus());
        response.setActive(cylinder.isActive());
        response.setCreatedAt(cylinder.getCreatedAt());
        response.setUpdatedAt(cylinder.getUpdatedAt());

        return response;
    }

}