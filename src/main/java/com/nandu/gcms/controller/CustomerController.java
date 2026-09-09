package com.nandu.gcms.controller;

import com.nandu.gcms.dto.request.CustomerRequest;
import com.nandu.gcms.dto.response.CustomerResponse;
import com.nandu.gcms.payload.ApiResponse;
import com.nandu.gcms.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse response = customerService.createCustomer(request);

        ApiResponse<CustomerResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        "Customer created successfully.",
                        response
                );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getAllCustomers() {

        List<CustomerResponse> customers = customerService.getAllCustomers();

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Customers fetched successfully.",
                        customers)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(@PathVariable Long id) {

        CustomerResponse customer = customerService.getCustomerById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Customer fetched successfully.",
                        customer)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerRequest request) {

        CustomerResponse response = customerService.updateCustomer(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Customer updated successfully.",
                        response
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateCustomer(@PathVariable Long id) {

        customerService.deactivateCustomer(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Customer deactivated successfully.",
                        null
                )
        );
    }
}