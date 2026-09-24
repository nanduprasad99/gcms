package com.nandu.gcms.repository;

import com.nandu.gcms.entity.BookingCylinder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingCylinderRepository
        extends JpaRepository<BookingCylinder, Long> {

    List<BookingCylinder> findByBookingId(Long bookingId);

    List<BookingCylinder> findByCylinderId(Long cylinderId);

    boolean existsByBookingIdAndCylinderId(
            Long bookingId,
            Long cylinderId);
}