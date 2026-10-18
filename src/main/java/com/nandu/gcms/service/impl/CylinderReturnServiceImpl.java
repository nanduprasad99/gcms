package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.CylinderReturnRequest;
import com.nandu.gcms.dto.response.CylinderReturnResponse;
import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.entity.BookingCylinder;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.entity.CylinderReturn;
import com.nandu.gcms.entity.Customer;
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
import com.nandu.gcms.repository.CustomerRepository;
import com.nandu.gcms.repository.UserRepository;
import com.nandu.gcms.service.CylinderReturnService;

import jakarta.transaction.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CylinderReturnServiceImpl implements CylinderReturnService {

    private final CylinderReturnRepository cylinderReturnRepository;
    private final BookingRepository bookingRepository;
    private final BookingCylinderRepository bookingCylinderRepository;
    private final CylinderRepository cylinderRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public CylinderReturnServiceImpl(
            CylinderReturnRepository cylinderReturnRepository,
            BookingRepository bookingRepository,
            BookingCylinderRepository bookingCylinderRepository,
            CylinderRepository cylinderRepository,
            CustomerRepository customerRepository,
            UserRepository userRepository) {

        this.cylinderReturnRepository = cylinderReturnRepository;
        this.bookingRepository = bookingRepository;
        this.bookingCylinderRepository = bookingCylinderRepository;
        this.cylinderRepository = cylinderRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // CREATE MULTIPLE RETURN REQUESTS
    // POST /api/cylinder-returns
    // =========================================================

    @Override
    @Transactional
    public List<CylinderReturnResponse> requestReturns(
            CylinderReturnRequest request) {

        User staff = getLoggedInUser();

        if (staff.getRole() != Role.STAFF) {
            throw new IllegalStateException(
                    "Only staff can submit cylinder return requests");
        }

        if (request.getCustomerId() == null) {
            throw new IllegalStateException(
                    "Please select a customer");
        }

        if (request.getCylinderNumbers() == null
                || request.getCylinderNumbers().isEmpty()) {
            throw new IllegalStateException(
                    "Enter at least one cylinder ID");
        }

        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Selected customer was not found"));

        Booking selectedBooking = null;

        if (request.getBookingId() != null) {

            selectedBooking = bookingRepository
                    .findById(request.getBookingId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Selected booking was not found"));

            validateStaffOwnership(selectedBooking);

            if (!selectedBooking.isActive()) {
                throw new IllegalStateException(
                        "Selected booking is inactive");
            }

            if (selectedBooking.getStatus()
                    != BookingStatus.DELIVERED) {
                throw new IllegalStateException(
                        "Returns are allowed only for delivered bookings");
            }

            if (selectedBooking.getCustomer() == null
                    || !selectedBooking.getCustomer()
                    .getId().equals(customer.getId())) {
                throw new IllegalStateException(
                        "Selected booking does not belong to "
                                + customer.getCustomerName());
            }
        }

        // Normalize IDs and reject duplicate IDs in one submission.
        List<String> cylinderNumbers = new ArrayList<>();
        Set<String> uniqueNumbers = new HashSet<>();

        for (String value : request.getCylinderNumbers()) {

            if (value == null || value.trim().isEmpty()) {
                continue;
            }

            String cylinderNumber = value.trim();

            if (!uniqueNumbers.add(
                    cylinderNumber.toUpperCase())) {
                throw new IllegalStateException(
                        "Cylinder " + cylinderNumber
                                + " was entered more than once");
            }

            cylinderNumbers.add(cylinderNumber);
        }

        if (cylinderNumbers.isEmpty()) {
            throw new IllegalStateException(
                    "Enter at least one valid cylinder ID");
        }

        List<CylinderReturnResponse> responses =
                new ArrayList<>();

        // Validate and save inside one transaction.
        for (String cylinderNumber : cylinderNumbers) {

            Cylinder cylinder = cylinderRepository
                    .findByCylinderNumber(cylinderNumber)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Cylinder " + cylinderNumber
                                            + " was not found"));

            if (!cylinder.isActive()) {
                throw new IllegalStateException(
                        "Cylinder " + cylinderNumber
                                + " is inactive");
            }

            if (cylinder.getStatus()
                    != CylinderStatus.WITH_CUSTOMER) {
                throw new IllegalStateException(
                        "Cylinder " + cylinderNumber
                                + " is not currently with customer "
                                + customer.getCustomerName());
            }

            validateCylinderBelongsToCustomer(
                    cylinder,
                    customer,
                    selectedBooking,
                    cylinderNumber);

            boolean pendingRequestExists =
                    cylinderReturnRepository
                            .existsByCylinderIdAndStatus(
                                    cylinder.getId(),
                                    ReturnStatus.PENDING);

            if (pendingRequestExists) {
                throw new IllegalStateException(
                        "A pending return request already exists for cylinder "
                                + cylinderNumber);
            }

            CylinderReturn cylinderReturn =
                    new CylinderReturn();

            cylinderReturn.setCustomer(customer);
            cylinderReturn.setRequestedBy(staff);
            cylinderReturn.setBooking(selectedBooking);
            cylinderReturn.setCylinder(cylinder);
            cylinderReturn.setStatus(ReturnStatus.PENDING);

            CylinderReturn saved =
                    cylinderReturnRepository.save(cylinderReturn);

            responses.add(CylinderReturnMapper.toResponse(saved));
        }

        return responses;
    }

    // =========================================================
    // VERIFY THAT CYLINDER BELONGS TO SELECTED CUSTOMER
    // =========================================================

    private void validateCylinderBelongsToCustomer(
            Cylinder cylinder,
            Customer customer,
            Booking selectedBooking,
            String cylinderNumber) {

        List<BookingCylinder> history =
                bookingCylinderRepository
                        .findByCylinderId(cylinder.getId());

        List<Booking> deliveredBookings = history.stream()
                .map(BookingCylinder::getBooking)
                .filter(booking ->
                        booking != null
                                && booking.getCustomer() != null
                                && booking.getStatus()
                                == BookingStatus.DELIVERED)
                .toList();

        if (deliveredBookings.isEmpty()) {
            throw new IllegalStateException(
                    "Cylinder " + cylinderNumber
                            + " has no delivered booking history");
        }

        // If a booking is selected, the cylinder must be linked to
        // that exact booking and that booking must belong to customer.
        if (selectedBooking != null) {

            boolean inSelectedBooking = history.stream()
                    .anyMatch(item -> {
                        Booking booking = item.getBooking();

                        return booking != null
                                && booking.getId()
                                .equals(selectedBooking.getId())
                                && booking.getCustomer() != null
                                && booking.getCustomer().getId()
                                .equals(customer.getId())
                                && booking.getStatus()
                                == BookingStatus.DELIVERED;
                    });

            if (!inSelectedBooking) {
                throw new IllegalStateException(
                        "Cylinder " + cylinderNumber
                                + " is not in Booking #"
                                + selectedBooking.getId()
                                + " for customer "
                                + customer.getCustomerName());
            }

            return;
        }

        /*
         * No booking selected:
         * Use the latest delivered booking ID as a fallback.
         *
         * If booking IDs do not represent delivery order in your
         * system, replace this with your actual delivery timestamp.
         */
        Booking latestDeliveredBooking = deliveredBookings.stream()
                .max(Comparator.comparing(Booking::getId))
                .orElseThrow();

        if (!latestDeliveredBooking.getCustomer()
                .getId().equals(customer.getId())) {
            throw new IllegalStateException(
                    "Cylinder " + cylinderNumber
                            + " is not with customer "
                            + customer.getCustomerName());
        }
    }

    // =========================================================
    // GET MY RETURNS
    // =========================================================

    @Override
    public List<CylinderReturnResponse> getMyReturns() {

        User user = getLoggedInUser();

        List<CylinderReturn> returns;

        if (user.getRole() == Role.ADMIN) {
            returns = cylinderReturnRepository.findAll();
        } else {
            returns = cylinderReturnRepository
                    .findByRequestedByIdOrderByReturnedAtDesc(
                            user.getId());
        }

        return returns.stream()
                .map(CylinderReturnMapper::toResponse)
                .toList();
    }

    // =========================================================
    // LEGACY SINGLE RETURN ENDPOINT
    // POST /api/cylinder-returns/booking/{bookingId}
    // =========================================================

    @Override
    @Transactional
    public CylinderReturnResponse requestReturn(
            Long bookingId,
            CylinderReturnRequest request) {

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        if (request.getCylinderNumbers() == null
                || request.getCylinderNumbers().isEmpty()) {
            throw new IllegalStateException(
                    "Enter a cylinder ID");
        }

        CylinderReturnRequest singleRequest =
                new CylinderReturnRequest();

        singleRequest.setCustomerId(
                booking.getCustomer().getId());

        singleRequest.setBookingId(bookingId);

        singleRequest.setCylinderNumbers(
                List.of(request.getCylinderNumbers().get(0)));

        List<CylinderReturnResponse> result =
                requestReturns(singleRequest);

        return result.get(0);
    }

    // =========================================================
    // GET RETURNS BY BOOKING
    // =========================================================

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

    // =========================================================
    // APPROVE RETURN
    // Only approval moves WITH_CUSTOMER -> EMP_STOCK
    // =========================================================

    @Override
    @Transactional
    public CylinderReturnResponse approveReturn(Long returnId) {

        User user = getLoggedInUser();

        if (user.getRole() != Role.ADMIN) {
            throw new IllegalStateException(
                    "Only Admin can approve return requests");
        }

        CylinderReturn cylinderReturn =
                cylinderReturnRepository.findById(returnId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"));

        if (cylinderReturn.getStatus()
                != ReturnStatus.PENDING) {
            throw new IllegalStateException(
                    "Return request is not pending");
        }

        Cylinder cylinder = cylinderReturn.getCylinder();

        if (cylinder.getStatus()
                != CylinderStatus.WITH_CUSTOMER) {
            throw new IllegalStateException(
                    "Cylinder " + cylinder.getCylinderNumber()
                            + " is no longer with customer");
        }

        cylinder.setStatus(CylinderStatus.EMP_STOCK);
        cylinderRepository.save(cylinder);

        cylinderReturn.setStatus(ReturnStatus.APPROVED);

        CylinderReturn updated =
                cylinderReturnRepository.save(cylinderReturn);

        return CylinderReturnMapper.toResponse(updated);
    }

    // =========================================================
    // REJECT RETURN
    // =========================================================

    @Override
    @Transactional
    public CylinderReturnResponse rejectReturn(Long returnId) {

        User user = getLoggedInUser();

        if (user.getRole() != Role.ADMIN) {
            throw new IllegalStateException(
                    "Only Admin can reject return requests");
        }

        CylinderReturn cylinderReturn =
                cylinderReturnRepository.findById(returnId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Return request not found"));

        if (cylinderReturn.getStatus()
                != ReturnStatus.PENDING) {
            throw new IllegalStateException(
                    "Return request is not pending");
        }

        cylinderReturn.setStatus(ReturnStatus.REJECTED);

        CylinderReturn updated =
                cylinderReturnRepository.save(cylinderReturn);

        return CylinderReturnMapper.toResponse(updated);
    }

    // =========================================================
    // AUTHENTICATION HELPERS
    // =========================================================

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException(
                    "Please log in again");
        }

        return userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Logged-in user was not found"));
    }

    private void validateStaffOwnership(Booking booking) {

        User loggedInUser = getLoggedInUser();

        if (loggedInUser.getRole() == Role.STAFF) {

            if (booking.getStaff() == null
                    || !booking.getStaff().getId()
                    .equals(loggedInUser.getId())) {
                throw new IllegalStateException(
                        "You are not assigned to this booking");
            }
        }
    }
}