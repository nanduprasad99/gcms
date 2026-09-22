package com.nandu.gcms.repository;

import com.nandu.gcms.entity.RefillCylinder;
import com.nandu.gcms.enums.RefillStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefillCylinderRepository
        extends JpaRepository<RefillCylinder, Long> {

    List<RefillCylinder> findByRefillId(Long refillId);

    boolean existsByRefillIdAndCylinderId(Long refillId, Long cylinderId);

    boolean existsByCylinderIdAndRefill_Status(
            Long cylinderId,
            RefillStatus status);

    boolean existsByCylinderIdAndRefill_StatusIn(
            Long cylinderId,
            List<RefillStatus> statuses);
}