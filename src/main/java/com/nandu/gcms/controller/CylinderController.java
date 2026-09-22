package com.nandu.gcms.controller;

import com.nandu.gcms.dto.request.CylinderRequest;
import com.nandu.gcms.dto.response.CylinderLookupResponse;
import com.nandu.gcms.dto.response.CylinderResponse;
import com.nandu.gcms.payload.ApiResponse;
import com.nandu.gcms.service.CylinderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cylinders")
public class CylinderController {

    private final CylinderService cylinderService;

    public CylinderController(CylinderService cylinderService) {
        this.cylinderService = cylinderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CylinderResponse>> createCylinder(
            @Valid @RequestBody CylinderRequest request) {

        CylinderResponse response = cylinderService.createCylinder(request);

        ApiResponse<CylinderResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        "Cylinder created successfully.",
                        response
                );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CylinderResponse>>> getAllCylinders() {

        List<CylinderResponse> cylinders = cylinderService.getAllCylinders();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinders fetched successfully.",
                        cylinders
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CylinderResponse>> getCylinderById(
            @PathVariable Long id) {

        CylinderResponse cylinder = cylinderService.getCylinderById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder fetched successfully.",
                        cylinder
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CylinderResponse>> updateCylinder(
            @PathVariable Long id,
            @Valid @RequestBody CylinderRequest request) {

        CylinderResponse response = cylinderService.updateCylinder(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder updated successfully.",
                        response
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateCylinder(
            @PathVariable Long id) {

        cylinderService.deactivateCylinder(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder deactivated successfully.",
                        null
                )
        );
    }

    @GetMapping("/lookup/{cylinderNumber}")
    public ResponseEntity<ApiResponse<CylinderLookupResponse>> lookupCylinder(
            @PathVariable String cylinderNumber) {

        CylinderLookupResponse response =
                cylinderService.lookupCylinder(cylinderNumber);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder details fetched successfully.",
                        response));
    }
}