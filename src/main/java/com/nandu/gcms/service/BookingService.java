package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.BookingCylinderRequest;
import com.nandu.gcms.dto.request.BookingRequest;
import com.nandu.gcms.dto.response.BookingResponse;

import java.util.List;

public interface BookingService {

    BookingResponse createBooking(BookingRequest request);

    BookingResponse getBookingById(Long id);

    List<BookingResponse> getAllBookings();

    BookingResponse updateBooking(Long id, BookingRequest request);

    void deactivateBooking(Long id);

    BookingResponse deliverBooking(Long id);

    BookingResponse returnCylinder(Long id);

    BookingResponse assignStaff(Long bookingId, Long staffId);

    BookingResponse addCylinderToBooking(
            Long bookingId,
            BookingCylinderRequest request);

    BookingResponse markLoaded(Long bookingId);
}