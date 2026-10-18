package com.nandu.gcms.controller;

import com.nandu.gcms.dto.request.RefillRequest;
import com.nandu.gcms.dto.response.RefillResponse;
import com.nandu.gcms.payload.ApiResponse;
import com.nandu.gcms.service.RefillService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/refills")
public class RefillController {

    private final RefillService refillService;

    public RefillController(RefillService refillService) {
        this.refillService = refillService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RefillResponse>> createRefill(
            @Valid @RequestBody RefillRequest request) {

        RefillResponse response =
                refillService.createRefill(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refill created successfully.",
                        response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RefillResponse>>> getAllRefills() {

        List<RefillResponse> response =
                refillService.getAllRefills();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refills fetched successfully.",
                        response));
    }

    @GetMapping("/{refillId}")
    public ResponseEntity<ApiResponse<RefillResponse>> getRefillById(
            @PathVariable Long refillId) {

        RefillResponse response =
                refillService.getRefillById(refillId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refill fetched successfully.",
                        response));
    }

    @PutMapping("/{refillId}/approve")
    public ResponseEntity<ApiResponse<RefillResponse>> approveRefill(
            @PathVariable Long refillId) {

        RefillResponse response =
                refillService.approveRefill(refillId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refill approved successfully.",
                        response));
    }

    @PutMapping("/{refillId}/reject")
    public ResponseEntity<ApiResponse<RefillResponse>> rejectRefill(
            @PathVariable Long refillId) {

        RefillResponse response =
                refillService.rejectRefill(refillId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refill rejected successfully.",
                        response));
    }

    @PutMapping("/{refillId}/load")
    public ResponseEntity<ApiResponse<RefillResponse>> markLoadedForRefill(
            @PathVariable Long refillId) {

        RefillResponse response =
                refillService.markLoadedForRefill(refillId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refill marked as loaded successfully.",
                        response));
    }

    @PutMapping("/{refillId}/complete")
    public ResponseEntity<ApiResponse<RefillResponse>> completeRefill(
            @PathVariable Long refillId) {

        RefillResponse response =
                refillService.completeRefill(refillId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Refill completed successfully.",
                        response));
    }
}