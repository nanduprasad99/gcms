package com.nandu.gcms.repository;

import com.nandu.gcms.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

    List<Driver> findByActiveTrue();
}