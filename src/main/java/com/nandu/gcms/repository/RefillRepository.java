package com.nandu.gcms.repository;

import com.nandu.gcms.entity.Refill;
import com.nandu.gcms.enums.RefillStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefillRepository extends JpaRepository<Refill, Long> {

    List<Refill> findByStatus(RefillStatus status);

    List<Refill> findByDriverId(Long driverId);
}