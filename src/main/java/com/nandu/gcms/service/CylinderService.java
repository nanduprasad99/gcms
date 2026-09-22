package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.CylinderRequest;
import com.nandu.gcms.dto.response.CylinderLookupResponse;
import com.nandu.gcms.dto.response.CylinderResponse;

import java.util.List;

public interface CylinderService {

    CylinderResponse createCylinder(CylinderRequest request);

    CylinderResponse getCylinderById(Long id);

    List<CylinderResponse> getAllCylinders();

    CylinderResponse updateCylinder(Long id, CylinderRequest request);

    void deactivateCylinder(Long id);

    CylinderLookupResponse lookupCylinder(String cylinderNumber);
}