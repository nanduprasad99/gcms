package com.nandu.gcms.repository;

import com.nandu.gcms.entity.CylinderReturn;
import com.nandu.gcms.enums.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CylinderReturnRepository
        extends JpaRepository<CylinderReturn, Long> {

    List<CylinderReturn> findByBookingId(Long bookingId);

    boolean existsByBookingIdAndCylinderId(Long bookingId, Long cylinderId);

    long countByStatus(ReturnStatus status);

    long countByStatusAndBookingActiveTrue(ReturnStatus status);
}