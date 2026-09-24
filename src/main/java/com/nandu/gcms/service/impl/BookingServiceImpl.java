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

    @Override
    public BookingResponse addCylinderToBooking(
            Long bookingId,
            BookingCylinderRequest request) {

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
                    "Staff must be assigned before loading cylinders");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Cylinders cannot be loaded in current booking status");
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

        if (cylinder.getStatus() != CylinderStatus.IN_STOCK) {
            throw new IllegalStateException(
                    "Cylinder is not available in stock");
        }

        boolean alreadyAdded =
                bookingCylinderRepository
                        .existsByBookingIdAndCylinderId(
                                bookingId,
                                cylinder.getId());

        if (alreadyAdded) {
            throw new IllegalStateException(
                    "Cylinder is already added to this booking");
        }

        BookingItem matchingItem =
                booking.getItems()
                        .stream()
                        .filter(item ->
                                item.getGasType()
                                        == cylinder.getGasType())
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Cylinder gas type is not required for this booking"));

        long loadedQuantity =
                bookingCylinderRepository
                        .findByBookingId(bookingId)
                        .stream()
                        .map(BookingCylinder::getCylinder)
                        .filter(loadedCylinder ->
                                loadedCylinder.getGasType()
                                        == matchingItem.getGasType())
                        .count();

        if (loadedQuantity >= matchingItem.getQuantity()) {
            throw new IllegalStateException(
                    "Required quantity already loaded for "
                            + matchingItem.getGasType());
        }

        BookingCylinder bookingCylinder =
                new BookingCylinder();

        bookingCylinder.setBooking(booking);
        bookingCylinder.setCylinder(cylinder);

        bookingCylinderRepository.save(bookingCylinder);

        cylinder.setStatus(CylinderStatus.ASSIGNED);
        cylinderRepository.save(cylinder);

        return BookingMapper.toResponse(booking);
    }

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
                                + " requirement not completely loaded. Required: "
                                + item.getQuantity()
                                + ", Loaded: "
                                + loadedQuantity);
            }
        }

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

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            cylinder.setStatus(
                    CylinderStatus.WITH_CUSTOMER);

            cylinderRepository.save(cylinder);
        }

        booking.setStatus(
                BookingStatus.DELIVERED);

        booking.setDeliveryDate(
                java.time.LocalDate.now());

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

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

        for (BookingCylinder bookingCylinder :
                bookingCylinders) {

            Cylinder cylinder =
                    bookingCylinder.getCylinder();

            cylinder.setStatus(
                    CylinderStatus.IN_STOCK);

            cylinderRepository.save(cylinder);
        }

        booking.setActive(false);

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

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
                                + " requirement not completely loaded. Required: "
                                + item.getQuantity()
                                + ", Loaded: "
                                + loadedQuantity);
            }
        }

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

        booking.setStatus(
                BookingStatus.LOADED);

        Booking updatedBooking =
                bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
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