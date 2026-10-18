
package com.nandu.gcms.repository;

import com.nandu.gcms.entity.CylinderReturn;
import com.nandu.gcms.enums.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CylinderReturnRepository
        extends JpaRepository<CylinderReturn, Long> {

    List<CylinderReturn> findByBookingId(Long bookingId);

    List<CylinderReturn> findByRequestedByIdOrderByReturnedAtDesc(
            Long requestedById);

    boolean existsByBookingIdAndCylinderId(
            Long bookingId, Long cylinderId);

    boolean existsByCylinderIdAndStatus(
            Long cylinderId, ReturnStatus status);

    long countByStatus(ReturnStatus status);

    // Use this instead of the old BookingActive-based count
    // where optional bookings must also be included.
    long countByStatusAndCylinderActiveTrue(ReturnStatus status);
}
