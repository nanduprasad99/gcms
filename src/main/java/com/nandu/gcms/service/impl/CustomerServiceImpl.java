package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.CustomerRequest;
import com.nandu.gcms.dto.response.CustomerResponse;
import com.nandu.gcms.entity.Customer;
import com.nandu.gcms.exception.DuplicateResourceException;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.CustomerMapper;
import com.nandu.gcms.repository.CustomerRepository;
import com.nandu.gcms.service.CustomerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        // Check duplicate mobile number
        if (customerRepository.existsByMobile(request.getMobile())) {
            throw new DuplicateResourceException("Mobile number already exists");
        }

        // Convert Request DTO to Entity
        Customer customer = CustomerMapper.toEntity(request);

        // Save into database
        Customer savedCustomer = customerRepository.save(customer);

        // Convert Entity to Response DTO
        return CustomerMapper.toResponse(savedCustomer);
    }

    @Override
    public CustomerResponse getCustomerById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        return CustomerMapper.toResponse(customer);
    }

    @Override
    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findByActiveTrue()
                .stream()
                .map(CustomerMapper::toResponse)
                .toList();
    }

    @Override
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        customer.setCustomerName(request.getCustomerName());
        customer.setMobile(request.getMobile());
        customer.setAddress(request.getAddress());

        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerMapper.toResponse(updatedCustomer);
    }

    @Override
    public void deactivateCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        customer.setActive(false);

        customerRepository.save(customer);
    }
}