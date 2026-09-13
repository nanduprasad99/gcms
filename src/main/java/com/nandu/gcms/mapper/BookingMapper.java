package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.response.BookingResponse;
import com.nandu.gcms.entity.Booking;

public class BookingMapper {

    public static BookingResponse toResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setId(booking.getId());

        response.setCustomerId(booking.getCustomer().getId());
        response.setCustomerName(booking.getCustomer().getCustomerName());

        response.setCylinderId(booking.getCylinder().getId());
        response.setCylinderNumber(booking.getCylinder().getCylinderNumber());

        response.setBookingDate(booking.getBookingDate());
        response.setDeliveryDate(booking.getDeliveryDate());

        response.setStatus(booking.getStatus());

        response.setActive(booking.isActive());

        response.setCreatedAt(booking.getCreatedAt());
        response.setUpdatedAt(booking.getUpdatedAt());

        return response;
    }
}