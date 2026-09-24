package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.CylinderReturnRequest;
import com.nandu.gcms.dto.response.CylinderReturnResponse;
import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.entity.BookingCylinder;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.entity.CylinderReturn;
import com.nandu.gcms.entity.User;
import com.nandu.gcms.enums.BookingStatus;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.ReturnStatus;
import com.nandu.gcms.enums.Role;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.CylinderReturnMapper;
import com.nandu.gcms.repository.BookingCylinderRepository;
import com.nandu.gcms.repository.BookingRepository;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.repository.CylinderReturnRepository;
import com.nandu.gcms.repository.UserRepository;
import com.nandu.gcms.service.CylinderReturnService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CylinderReturnServiceImpl
        implements CylinderReturnService {

    private final CylinderReturnRepository cylinderReturnRepository;
    private final BookingRepository bookingRepository;
    private final BookingCylinderRepository bookingCylinderRepository;
    private final CylinderRepository cylinderRepository;
    private final UserRepository userRepository;

    public CylinderReturnServiceImpl(
            CylinderReturnRepository cylinderReturnRepository,
            BookingRepository bookingRepository,
            BookingCylinderRepository bookingCylinderRepository,
            CylinderRepository cylinderRepository,
            UserRepository userRepository) {

        this.cylinderReturnRepository =
                cylinderReturnRepository;

        this.bookingRepository =
                bookingRepository;

        this.bookingCylinderRepository =
                bookingCylinderRepository;

        this.cylinderRepository =
                cylinderRepository;

        this.userRepository =
                userRepository;
    }

    @Override
    public CylinderReturnResponse requestReturn(
            Long bookingId,
            CylinderReturnRequest request) {

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        validateStaffOwnership(booking);

        if (!booking.isActive()) {
            throw new IllegalStateException(
                    "Booking is inactive");
        }

        if (booking.getStatus()
                != BookingStatus.DELIVERED) {

            throw new IllegalStateException(
                    "Cylinders can be returned only for delivered bookings");
        }

        if (booking.getCustomer() == null) {
            throw new IllegalStateException(
                    "Booking has no customer");
        }

        Cylinder cylinder = cylinderRepository
                .findByCylinderNumber(
                        request.getCylinderNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cylinder not found"));

        if (!cylinder.isActive()) {
            throw new IllegalStateException(
                    "Cylinder is inactive");
        }

        if (cylinder.getStatus()
                != CylinderStatus.WITH_CUSTOMER) {

            throw new IllegalStateException(
                    "Cylinder is not currently with customer");
        }

        /*
         * Check whether this cylinder currently belongs
         * to the customer of the current booking.
         *
         * A cylinder may have been delivered to this
         * customer in an earlier booking.
         */
        List<BookingCylinder> cylinderHistory =
                bookingCylinderRepository
                        .findByCylinderId(cylinder.getId());

        boolean belongsToCustomer =
                cylinderHistory.stream()
                        .anyMatch(bookingCylinder -> {

                            Booking previousBooking =
                                    bookingCylinder.getBooking();

                            return previousBooking != null
                                    && previousBooking
                                    .getCustomer() != null
                                    && previousBooking
                                    .getCustomer()
                                    .getId()
                                    .equals(
                                            booking
                                                    .getCustomer()
                                                    .getId())
                                    && previousBooking
                                    .getStatus()
                                    == BookingStatus.DELIVERED;
                        });

        if (!belongsToCustomer) {
            throw new IllegalStateException(
                    "Cylinder does not currently belong to this customer");
        }

        boolean alreadyReturned =
                cylinderReturnRepository
                        .existsByBookingIdAndCylinderId(
                                bookingId,
                                cylinder.getId());

        if (alreadyReturned) {
            throw new IllegalStateException(
                    "Return request already exists for this cylinder");
        }

        CylinderReturn cylinderReturn =
                new CylinderReturn();

        cylinderReturn.setBooking(booking);
        cylinderReturn.setCylinder(cylinder);
        cylinderReturn.setStatus(
                ReturnStatus.PENDING);

        CylinderReturn savedReturn =
                cylinderReturnRepository
                        .save(cylinderReturn);

        return CylinderReturnMapper
                .toResponse(savedReturn);
    }

    @Override
    public List<CylinderReturnResponse> getReturnsByBooking(
            Long bookingId) {

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        validateStaffOwnership(booking);

        return cylinderReturnRepository
                .findByBookingId(bookingId)
                .stream()
                .map(CylinderReturnMapper::toResponse)
                .toList();
    }

    @Override
    public CylinderReturnResponse approveReturn(
            Long returnId) {

        CylinderReturn cylinderReturn =
                cylinderReturnRepository
                        .findById(returnId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"));

        if (cylinderReturn.getStatus()
                != ReturnStatus.PENDING) {

            throw new IllegalStateException(
                    "Return request is not pending");
        }

        Cylinder cylinder =
                cylinderReturn.getCylinder();

        if (cylinder.getStatus()
                != CylinderStatus.WITH_CUSTOMER) {

            throw new IllegalStateException(
                    "Cylinder is not currently with customer");
        }

        cylinder.setStatus(
                CylinderStatus.EMP_STOCK);

        cylinderRepository.save(cylinder);

        cylinderReturn.setStatus(
                ReturnStatus.APPROVED);

        CylinderReturn updatedReturn =
                cylinderReturnRepository
                        .save(cylinderReturn);

        return CylinderReturnMapper
                .toResponse(updatedReturn);
    }

    @Override
    public CylinderReturnResponse rejectReturn(
            Long returnId) {

        CylinderReturn cylinderReturn =
                cylinderReturnRepository
                        .findById(returnId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"));

        if (cylinderReturn.getStatus()
                != ReturnStatus.PENDING) {

            throw new IllegalStateException(
                    "Return request is not pending");
        }

        cylinderReturn.setStatus(
                ReturnStatus.REJECTED);

        CylinderReturn updatedReturn =
                cylinderReturnRepository
                        .save(cylinderReturn);

        return CylinderReturnMapper
                .toResponse(updatedReturn);
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        String username = authentication.getName();

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    private void validateStaffOwnership(Booking booking) {

        User loggedInUser = getLoggedInUser();

        if (loggedInUser.getRole() == Role.STAFF) {

            if (booking.getStaff() == null
                    || !booking.getStaff()
                    .getId()
                    .equals(loggedInUser.getId())) {

                throw new IllegalStateException(
                        "You are not assigned to this booking");
            }
        }
    }
}