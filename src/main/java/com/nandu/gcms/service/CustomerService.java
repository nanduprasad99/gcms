package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.CustomerRequest;
import com.nandu.gcms.dto.response.CustomerResponse;

import java.util.List;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse getCustomerById(Long id);

    List<CustomerResponse> getAllCustomers();

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    void deactivateCustomer(Long id);

}