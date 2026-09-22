package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.DriverRequest;
import com.nandu.gcms.dto.response.DriverResponse;
import com.nandu.gcms.entity.Driver;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.DriverMapper;
import com.nandu.gcms.repository.DriverRepository;
import com.nandu.gcms.service.DriverService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;

    public DriverServiceImpl(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Override
    public DriverResponse createDriver(DriverRequest request) {

        if (driverRepository.existsByMobile(request.getMobile())) {
            throw new IllegalStateException(
                    "Driver with this mobile number already exists");
        }

        Driver driver = new Driver();

        driver.setDriverName(request.getDriverName());
        driver.setMobile(request.getMobile());
        driver.setActive(true);

        Driver savedDriver = driverRepository.save(driver);

        return DriverMapper.toResponse(savedDriver);
    }

    @Override
    public List<DriverResponse> getAllDrivers() {

        return driverRepository.findAll()
                .stream()
                .map(DriverMapper::toResponse)
                .toList();
    }

    @Override
    public DriverResponse getDriverById(Long id) {

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Driver not found"));

        return DriverMapper.toResponse(driver);
    }

    @Override
    public DriverResponse updateDriver(
            Long id,
            DriverRequest request) {

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Driver not found"));

        if (!driver.getMobile().equals(request.getMobile())
                && driverRepository.existsByMobile(request.getMobile())) {

            throw new IllegalStateException(
                    "Driver with this mobile number already exists");
        }

        driver.setDriverName(request.getDriverName());
        driver.setMobile(request.getMobile());

        Driver updatedDriver = driverRepository.save(driver);

        return DriverMapper.toResponse(updatedDriver);
    }

    @Override
    public void deactivateDriver(Long id) {

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Driver not found"));

        driver.setActive(false);

        driverRepository.save(driver);
    }
}