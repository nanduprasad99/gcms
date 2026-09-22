package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.response.DriverResponse;
import com.nandu.gcms.entity.Driver;

public class DriverMapper {

    public static DriverResponse toResponse(Driver driver) {

        DriverResponse response = new DriverResponse();

        response.setId(driver.getId());
        response.setDriverName(driver.getDriverName());
        response.setMobile(driver.getMobile());
        response.setActive(driver.getActive());
        response.setCreatedAt(driver.getCreatedAt());
        response.setUpdatedAt(driver.getUpdatedAt());

        return response;
    }
}