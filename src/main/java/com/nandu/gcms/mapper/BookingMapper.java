package com.nandu.gcms.mapper;

import com.nandu.gcms.dto.response.BookingCylinderResponse;
import com.nandu.gcms.dto.response.BookingItemResponse;
import com.nandu.gcms.dto.response.BookingResponse;
import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.entity.BookingCylinder;
import com.nandu.gcms.entity.BookingItem;

import java.util.List;

public class BookingMapper {

    public static BookingResponse toResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setId(booking.getId());

        response.setCustomerId(
                booking.getCustomer().getId()
        );

        response.setCustomerName(
                booking.getCustomer().getCustomerName()
        );

        if (booking.getStaff() != null) {

            response.setStaffId(
                    booking.getStaff().getId()
            );

            response.setStaffName(
                    booking.getStaff().getUsername()
            );
        }

        List<BookingItemResponse> items =
                booking.getItems()
                        .stream()
                        .map(BookingMapper::toItemResponse)
                        .toList();

        response.setItems(items);

        List<BookingCylinderResponse> cylinders =
                booking.getBookingCylinders()
                        .stream()
                        .map(BookingMapper::toCylinderResponse)
                        .toList();

        response.setCylinders(cylinders);

        response.setBookingDate(
                booking.getBookingDate()
        );

        response.setDeliveryDate(
                booking.getDeliveryDate()
        );

        response.setStatus(
                booking.getStatus()
        );

        response.setActive(
                booking.isActive()
        );

        response.setCreatedAt(
                booking.getCreatedAt()
        );

        response.setUpdatedAt(
                booking.getUpdatedAt()
        );

        return response;
    }

    private static BookingItemResponse toItemResponse(
            BookingItem item) {

        BookingItemResponse response =
                new BookingItemResponse();

        response.setId(item.getId());

        response.setGasType(
                item.getGasType()
        );

        response.setQuantity(
                item.getQuantity()
        );

        return response;
    }

    private static BookingCylinderResponse toCylinderResponse(
            BookingCylinder bookingCylinder) {

        BookingCylinderResponse response =
                new BookingCylinderResponse();

        response.setId(
                bookingCylinder.getId()
        );

        response.setCylinderNumber(
                bookingCylinder
                        .getCylinder()
                        .getCylinderNumber()
        );

        response.setGasType(
                bookingCylinder
                        .getCylinder()
                        .getGasType()
        );

        return response;
    }
}