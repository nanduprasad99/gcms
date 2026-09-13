package com.nandu.gcms.repository;

import com.nandu.gcms.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

    List<Customer> findByActiveTrue();

    long countByActiveTrue();
    long countByActiveFalse();
}