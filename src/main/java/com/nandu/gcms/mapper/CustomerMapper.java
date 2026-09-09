package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.request.CustomerRequest;
import com.nandu.gcms.dto.response.CustomerResponse;
import com.nandu.gcms.entity.Customer;

public class CustomerMapper {

    private CustomerMapper() {
    }

    public static Customer toEntity(CustomerRequest request) {

        Customer customer = new Customer();

        customer.setCustomerName(request.getCustomerName());
        customer.setMobile(request.getMobile());
        customer.setAddress(request.getAddress());
        customer.setActive(true);

        return customer;
    }

    public static CustomerResponse toResponse(Customer customer) {

        CustomerResponse response = new CustomerResponse();

        response.setId(customer.getId());
        response.setCustomerName(customer.getCustomerName());
        response.setMobile(customer.getMobile());
        response.setAddress(customer.getAddress());
        response.setActive(customer.getActive());

        return response;
    }

    public static void updateEntity(Customer customer, CustomerRequest request) {

        customer.setCustomerName(request.getCustomerName());
        customer.setMobile(request.getMobile());
        customer.setAddress(request.getAddress());
    }
}