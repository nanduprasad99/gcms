package com.nandu.gcms.controller;

import com.nandu.gcms.dto.request.BookingCylinderRequest;
import com.nandu.gcms.dto.request.BookingRequest;
import com.nandu.gcms.dto.response.BookingResponse;
import com.nandu.gcms.payload.ApiResponse;
import com.nandu.gcms.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request) {

        BookingResponse response = bookingService.createBooking(request);

        return new ResponseEntity<>(
                new ApiResponse<>(
                        true,
                        "Booking created successfully.",
                        response
                ),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/{bookingId}/cylinders")
    public ResponseEntity<ApiResponse<BookingResponse>> addCylinderToBooking(
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingCylinderRequest request) {

        BookingResponse response =
                bookingService.addCylinderToBooking(bookingId, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder added to booking successfully.",
                        response
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings() {

        List<BookingResponse> bookings = bookingService.getAllBookings();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Bookings fetched successfully.",
                        bookings
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(
            @PathVariable Long id) {

        BookingResponse booking = bookingService.getBookingById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Booking fetched successfully.",
                        booking
                )
        );
    }

    @PutMapping("/{bookingId}/loaded")
    public ResponseEntity<ApiResponse<BookingResponse>> markLoaded(
            @PathVariable Long bookingId) {

        BookingResponse response =
                bookingService.markLoaded(bookingId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Booking marked as loaded successfully.",
                        response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequest request) {

        BookingResponse response =
                bookingService.updateBooking(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Booking updated successfully.",
                        response
                )
        );
    }

    @PutMapping("/{bookingId}/assign-staff/{staffId}")
    public ResponseEntity<ApiResponse<BookingResponse>> assignStaff(
            @PathVariable Long bookingId,
            @PathVariable Long staffId) {

        BookingResponse response =
                bookingService.assignStaff(bookingId, staffId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Staff assigned successfully.",
                        response
                )
        );
    }

    @PutMapping("/{id}/deliver")
    public ResponseEntity<ApiResponse<BookingResponse>> deliverBooking(
            @PathVariable Long id) {

        BookingResponse response = bookingService.deliverBooking(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Booking delivered successfully.",
                        response
                )
        );
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<ApiResponse<BookingResponse>> returnCylinder(
            @PathVariable Long id) {

        BookingResponse response = bookingService.returnCylinder(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cylinder returned successfully.",
                        response
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateBooking(
            @PathVariable Long id) {

        bookingService.deactivateBooking(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Booking deactivated successfully.",
                        null
                )
        );
    }
}