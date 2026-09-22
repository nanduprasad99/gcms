package com.nandu.gcms.controller;

import com.nandu.gcms.dto.request.CylinderReturnRequest;
import com.nandu.gcms.dto.response.CylinderReturnResponse;
import com.nandu.gcms.payload.ApiResponse;
import com.nandu.gcms.service.CylinderReturnService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cylinder-returns")
public class CylinderReturnController {

    private final CylinderReturnService cylinderReturnService;

    public CylinderReturnController(
            CylinderReturnService cylinderReturnService) {
        this.cylinderReturnService = cylinderReturnService;
    }

    @PostMapping("/booking/{bookingId}")
    public ResponseEntity<ApiResponse<CylinderReturnResponse>> requestReturn(
            @PathVariable Long bookingId,
            @Valid @RequestBody CylinderReturnRequest request) {

        CylinderReturnResponse response =
                cylinderReturnService.requestReturn(bookingId, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder return requested successfully.",
                        response));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<ApiResponse<List<CylinderReturnResponse>>> getReturnsByBooking(
            @PathVariable Long bookingId) {

        List<CylinderReturnResponse> response =
                cylinderReturnService.getReturnsByBooking(bookingId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder returns fetched successfully.",
                        response));
    }

    @PutMapping("/{returnId}/approve")
    public ResponseEntity<ApiResponse<CylinderReturnResponse>> approveReturn(
            @PathVariable Long returnId) {

        CylinderReturnResponse response =
                cylinderReturnService.approveReturn(returnId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder return approved successfully.",
                        response));
    }

    @PutMapping("/{returnId}/reject")
    public ResponseEntity<ApiResponse<CylinderReturnResponse>> rejectReturn(
            @PathVariable Long returnId) {

        CylinderReturnResponse response =
                cylinderReturnService.rejectReturn(returnId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder return rejected successfully.",
                        response));
    }
}