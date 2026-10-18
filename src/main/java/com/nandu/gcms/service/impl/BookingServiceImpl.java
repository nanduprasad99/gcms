package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.BookingCylinderRequest;
import com.nandu.gcms.dto.request.BookingRequest;
import com.nandu.gcms.dto.response.BookingResponse;
import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.entity.BookingCylinder;
import com.nandu.gcms.entity.BookingItem;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.entity.Customer;
import com.nandu.gcms.entity.User;
import com.nandu.gcms.enums.BookingStatus;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.Role;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.BookingMapper;
import com.nandu.gcms.repository.BookingCylinderRepository;
import com.nandu.gcms.repository.BookingRepository;
import com.nandu.gcms.repository.CustomerRepository;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.repository.UserRepository;
import com.nandu.gcms.service.BookingService;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final CylinderRepository cylinderRepository;
    private final BookingCylinderRepository bookingCylinderRepository;
    private final UserRepository userRepository;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository,
            CylinderRepository cylinderRepository,
            BookingCylinderRepository bookingCylinderRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.cylinderRepository = cylinderRepository;
        this.bookingCylinderRepository = bookingCylinderRepository;
        this.userRepository = userRepository;
    }

    // ============================================================
    // CREATE BOOKING
    // ============================================================

    @Override
    public BookingResponse createBooking(BookingRequest request) {

        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"));

        if (!customer.getActive()) {
            throw new IllegalStateException(
                    "Customer is inactive");
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setStatus(BookingStatus.PENDING);

        List<BookingItem> items = request.getItems()
                .stream()
                .map(itemRequest -> {

                    BookingItem item = new BookingItem();

                    item.setBooking(booking);
                    item.setGasType(itemRequest.getGasType());
                    item.setQuantity(itemRequest.getQuantity());

                    return item;
                })
                .toList();

        booking.setItems(items);

        Booking savedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(savedBooking);
    }

    // ============================================================
    // GET BOOKING BY ID
    // ============================================================

    @Override
    public BookingResponse getBookingById(Long id) {

        Booking booking = bookingRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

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

        return BookingMapper.toResponse(booking);
    }

    // ============================================================
    // GET ALL BOOKINGS
    // ============================================================

    @Override
    public List<BookingResponse> getAllBookings() {

        User loggedInUser = getLoggedInUser();

        List<Booking> bookings;

        if (loggedInUser.getRole() == Role.ADMIN) {

            bookings = bookingRepository.findAll();

        } else {

            bookings = bookingRepository
                    .findByStaffId(loggedInUser.getId());
        }

        return bookings.stream()
                .map(BookingMapper::toResponse)
                .toList();
    }

    // ============================================================
    // UPDATE BOOKING
    // ============================================================

    @Override
    public BookingResponse updateBooking(
            Long id,
            BookingRequest request) {

        Booking booking = bookingRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found"));

        if (!customer.getActive()) {
            throw new IllegalStateException(
                    "Customer is inactive");
        }

        booking.setCustomer(customer);

        booking.getItems().clear();

        request.getItems().forEach(itemRequest -> {

            BookingItem item = new BookingItem();

            item.setBooking(booking);
            item.setGasType(itemRequest.getGasType());
            item.setQuantity(itemRequest.getQuantity());

            booking.getItems().add(item);
        });

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    // ============================================================
    // ASSIGN STAFF
    // ============================================================

    @Override
    public BookingResponse assignStaff(
            Long bookingId,
            Long staffId) {

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        User staff = userRepository
                .findById(staffId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Staff not found"));

        if (!booking.isActive()) {
            throw new IllegalStateException(
                    "Booking is inactive");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Staff cannot be assigned in current booking status");
        }

        if (!staff.isActive()) {
            throw new IllegalStateException(
                    "Staff is inactive");
        }

        if (staff.getRole() != Role.STAFF) {
            throw new IllegalStateException(
                    "Selected user is not STAFF");
        }

        booking.setStaff(staff);

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    // ============================================================
    // ADD CYLINDER TO BOOKING
    // ============================================================

    @Override
    public BookingResponse addCylinderToBooking(
            Long bookingId,
            BookingCylinderRequest request) {

        // --------------------------------------------------------
        // 1. Find booking
        // --------------------------------------------------------

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        // --------------------------------------------------------
        // 2. Validate staff ownership
        // --------------------------------------------------------

        validateStaffOwnership(booking);

        // --------------------------------------------------------
        // 3. Validate booking
        // --------------------------------------------------------

        if (!booking.isActive()) {
            throw new IllegalStateException(
                    "Booking is inactive");
        }

        if (booking.getStaff() == null) {
            throw new IllegalStateException(
                    "Staff must be assigned before loading cylinders");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Cylinders cannot be loaded in current booking status");
        }

        // --------------------------------------------------------
        // 4. Validate cylinder number
        // --------------------------------------------------------

        if (request == null
                || request.getCylinderNumber() == null
                || request.getCylinderNumber().trim().isEmpty()) {

            throw new IllegalStateException(
                    "Cylinder number is required");
        }

        String cylinderNumber =
                request.getCylinderNumber().trim();

        // --------------------------------------------------------
        // 5. Find cylinder
        // --------------------------------------------------------

        Cylinder cylinder = cylinderRepository
                .findByCylinderNumber(cylinderNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cylinder not found: "
                                        + cylinderNumber));

        // --------------------------------------------------------
        // 6. Validate cylinder active
        // --------------------------------------------------------

        if (!cylinder.isActive()) {
            throw new IllegalStateException(
                    "Cylinder is inactive");
        }

        // --------------------------------------------------------
        // 7. Validate cylinder stock status
        // --------------------------------------------------------

        if (cylinder.getStatus() == null) {
            throw new IllegalStateException(
                    "Cylinder "
                            + cylinder.getCylinderNumber()
                            + " has no status");
        }

        if (cylinder.getStatus() != CylinderStatus.IN_STOCK) {

            throw new IllegalStateException(
                    "Cylinder "
                            + cylinder.getCylinderNumber()
                            + " is not available in stock. "
                            + "Current status: "
                            + cylinder.getStatus());
        }

        // --------------------------------------------------------
        // 8. Check duplicate cylinder
        // --------------------------------------------------------

        boolean alreadyAdded =
                bookingCylinderRepository
                        .existsByBookingIdAndCylinderId(
                                bookingId,
                                cylinder.getId());

        if (alreadyAdded) {
            throw new IllegalStateException(
                    "Cylinder is already added to this booking");
        }

        // --------------------------------------------------------
        // 9. Find matching gas requirement
        // --------------------------------------------------------

        BookingItem matchingItem =
                booking.getItems()
                        .stream()
                        .filter(item ->
                                item.getGasType()
                                        == cylinder.getGasType())
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Cylinder gas type "
                                                + cylinder.getGasType()
                                                + " is not required for this booking"));

        // --------------------------------------------------------
        // 10. Count already loaded cylinders
        // --------------------------------------------------------

        long loadedQuantity =
                bookingCylinderRepository
                        .findByBookingId(bookingId)
                        .stream()
                        .map(BookingCylinder::getCylinder)
                        .filter(loadedCylinder ->
                                loadedCylinder.getGasType()
                                        == matchingItem.getGasType())
                        .count();

        // --------------------------------------------------------
        // 11. Check required quantity
        // --------------------------------------------------------

        if (loadedQuantity >= matchingItem.getQuantity()) {

            throw new IllegalStateException(
                    "Required quantity already loaded for "
                            + matchingItem.getGasType()
                            + ". Required: "
                            + matchingItem.getQuantity()
                            + ", Loaded: "
                            + loadedQuantity);
        }

        // --------------------------------------------------------
        // 12. Create booking-cylinder relation
        // --------------------------------------------------------

        BookingCylinder bookingCylinder =
                new BookingCylinder();

        bookingCylinder.setBooking(booking);
        bookingCylinder.setCylinder(cylinder);

        bookingCylinderRepository.save(bookingCylinder);

        // --------------------------------------------------------
        // 13. Change cylinder status
        // IN_STOCK -> ASSIGNED
        // --------------------------------------------------------

        cylinder.setStatus(
                CylinderStatus.ASSIGNED);

        cylinderRepository.save(cylinder);

        // --------------------------------------------------------
        // 14. Return updated booking
        // --------------------------------------------------------

        return BookingMapper.toResponse(booking);
    }

    // ============================================================
    // DEACTIVATE BOOKING
    // ============================================================

    @Override
    public void deactivateBooking(Long id) {

        Booking booking = bookingRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        booking.setActive(false);

        bookingRepository.save(booking);
    }

    // ============================================================
    // DELIVER BOOKING
    // ============================================================

    @Override
    public BookingResponse deliverBooking(Long id) {

        Booking booking = bookingRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        validateStaffOwnership(booking);

        if (!booking.isActive()) {
            throw new IllegalStateException(
                    "Booking is inactive");
        }

        if (booking.getStaff() == null) {
            throw new IllegalStateException(
                    "Staff is not assigned to this booking");
        }

        if (booking.getStatus() != BookingStatus.LOADED) {
            throw new IllegalStateException(
                    "Booking cannot be delivered in current status");
        }

        List<BookingCylinder> bookingCylinders =
                bookingCylinderRepository
                        .findByBookingId(id);

        if (bookingCylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders are assigned to this booking");
        }

        // --------------------------------------------------------
        // Validate every booking requirement
        // --------------------------------------------------------

        for (BookingItem item : booking.getItems()) {

            long loadedQuantity =
                    bookingCylinders.stream()
                            .filter(bookingCylinder ->
                                    bookingCylinder
                                            .getCylinder()
                                            .getGasType()
                                            == item.getGasType())
                            .count();

            if (loadedQuantity != item.getQuantity()) {

                throw new IllegalStateException(
                        item.getGasType()
                                + " requirement not completely loaded. "
                                + "Required: "
                                + item.getQuantity()
                                + ", Loaded: "
                                + loadedQuantity);
            }
        }

        // --------------------------------------------------------
        // Validate cylinder status
        // --------------------------------------------------------

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            if (cylinder.getStatus()
                    != CylinderStatus.ASSIGNED) {

                throw new IllegalStateException(
                        "Cylinder "
                                + cylinder.getCylinderNumber()
                                + " is not assigned to this booking");
            }
        }

        // --------------------------------------------------------
        // ASSIGNED -> WITH_CUSTOMER
        // --------------------------------------------------------

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            cylinder.setStatus(
                    CylinderStatus.WITH_CUSTOMER);

            cylinderRepository.save(cylinder);
        }

        // --------------------------------------------------------
        // Update booking
        // --------------------------------------------------------

        booking.setStatus(
                BookingStatus.DELIVERED);

        booking.setDeliveryDate(
                LocalDate.now());

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    // ============================================================
    // RETURN CYLINDER
    // ============================================================

    @Override
    public BookingResponse returnCylinder(Long id) {

        Booking booking = bookingRepository
                .findById(id)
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
                    "Cylinders cannot be returned before delivery");
        }

        List<BookingCylinder> bookingCylinders =
                bookingCylinderRepository
                        .findByBookingId(id);

        if (bookingCylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders are assigned to this booking");
        }

        // --------------------------------------------------------
        // Validate cylinder status
        // --------------------------------------------------------

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            if (cylinder.getStatus()
                    != CylinderStatus.WITH_CUSTOMER) {

                throw new IllegalStateException(
                        "Cylinder "
                                + cylinder.getCylinderNumber()
                                + " is not currently with customer");
            }
        }

        // --------------------------------------------------------
        // WITH_CUSTOMER -> IN_STOCK
        // --------------------------------------------------------

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            cylinder.setStatus(
                    CylinderStatus.IN_STOCK);

            cylinderRepository.save(cylinder);
        }

        // --------------------------------------------------------
        // Close booking
        // --------------------------------------------------------

        booking.setActive(false);

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    // ============================================================
    // MARK BOOKING AS LOADED
    // ============================================================

    @Override
    public BookingResponse markLoaded(
            Long bookingId) {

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

        if (booking.getStaff() == null) {
            throw new IllegalStateException(
                    "Staff is not assigned to this booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Booking cannot be marked as loaded in current status");
        }

        List<BookingCylinder> bookingCylinders =
                bookingCylinderRepository
                        .findByBookingId(bookingId);

        if (bookingCylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders are loaded for this booking");
        }

        // --------------------------------------------------------
        // Validate required quantities
        // --------------------------------------------------------

        for (BookingItem item : booking.getItems()) {

            long loadedQuantity =
                    bookingCylinders.stream()
                            .filter(bc ->
                                    bc.getCylinder()
                                            .getGasType()
                                            == item.getGasType())
                            .count();

            if (loadedQuantity != item.getQuantity()) {

                throw new IllegalStateException(
                        item.getGasType()
                                + " requirement not completely loaded. "
                                + "Required: "
                                + item.getQuantity()
                                + ", Loaded: "
                                + loadedQuantity);
            }
        }

        // --------------------------------------------------------
        // Validate assigned status
        // --------------------------------------------------------

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            if (cylinder.getStatus()
                    != CylinderStatus.ASSIGNED) {

                throw new IllegalStateException(
                        "Cylinder "
                                + cylinder.getCylinderNumber()
                                + " is not assigned to this booking");
            }
        }

        // --------------------------------------------------------
        // Update booking status
        // --------------------------------------------------------

        booking.setStatus(
                BookingStatus.LOADED);

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    // ============================================================
    // GET LOGGED-IN USER
    // ============================================================

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String username =
                authentication.getName();

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    // ============================================================
    // VALIDATE STAFF OWNERSHIP
    // ============================================================

    private void validateStaffOwnership(
            Booking booking) {

        User loggedInUser =
                getLoggedInUser();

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