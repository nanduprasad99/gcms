package com.nandu.gcms.controller;

import com.nandu.gcms.dto.request.DriverRequest;
import com.nandu.gcms.dto.response.DriverResponse;
import com.nandu.gcms.payload.ApiResponse;
import com.nandu.gcms.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DriverResponse>> createDriver(
            @Valid @RequestBody DriverRequest request) {

        DriverResponse response = driverService.createDriver(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Driver created successfully.",
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DriverResponse>>> getAllDrivers() {

        List<DriverResponse> response = driverService.getAllDrivers();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Drivers fetched successfully.",
                        response
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> getDriverById(
            @PathVariable Long id) {

        DriverResponse response = driverService.getDriverById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Driver fetched successfully.",
                        response
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> updateDriver(
            @PathVariable Long id,
            @Valid @RequestBody DriverRequest request) {

        DriverResponse response =
                driverService.updateDriver(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Driver updated successfully.",
                        response
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateDriver(
            @PathVariable Long id) {

        driverService.deactivateDriver(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Driver deactivated successfully.",
                        null
                )
        );
    }
}