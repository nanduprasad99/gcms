package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.DriverRequest;
import com.nandu.gcms.dto.response.DriverResponse;

import java.util.List;

public interface DriverService {

    DriverResponse createDriver(DriverRequest request);

    List<DriverResponse> getAllDrivers();

    DriverResponse getDriverById(Long id);

    DriverResponse updateDriver(Long id, DriverRequest request);

    void deactivateDriver(Long id);
}