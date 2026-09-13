package com.nandu.gcms.repository;

import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    long countByStatus(BookingStatus status);

    long countByActiveTrue();

    long countByActiveFalse();
}