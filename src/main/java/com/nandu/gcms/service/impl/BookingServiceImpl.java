package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.BookingRequest;
import com.nandu.gcms.dto.response.BookingResponse;
import com.nandu.gcms.entity.*;
import com.nandu.gcms.enums.BookingStatus;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.BookingMapper;
import com.nandu.gcms.repository.*;
import com.nandu.gcms.service.BookingService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.nandu.gcms.repository.DriverRepository;
import com.nandu.gcms.dto.request.BookingCylinderRequest;
import com.nandu.gcms.entity.BookingItem;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final CylinderRepository cylinderRepository;
    private final BookingCylinderRepository bookingCylinderRepository;
    private final DriverRepository driverRepository;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository,
            CylinderRepository cylinderRepository,
            BookingCylinderRepository bookingCylinderRepository,
            DriverRepository driverRepository) {

        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.cylinderRepository = cylinderRepository;
        this.bookingCylinderRepository = bookingCylinderRepository;
        this.driverRepository = driverRepository;
    }

    @Override
    public BookingResponse createBooking(BookingRequest request) {

        // Check if customer exists
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        // Check if customer is active
        if (!customer.getActive()) {
            throw new IllegalStateException("Customer is inactive");
        }

        // Create booking
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setStatus(BookingStatus.PENDING);

        // Add booking items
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

        // Save booking and booking items
        Booking savedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(savedBooking);
    }

    @Override
    public BookingResponse getBookingById(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        return BookingMapper.toResponse(booking);
    }

    @Override
    public List<BookingResponse> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(BookingMapper::toResponse)
                .toList();
    }

    @Override
    public BookingResponse updateBooking(Long id, BookingRequest request) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        // Check if customer is active
        if (!customer.getActive()) {
            throw new IllegalStateException("Customer is inactive");
        }

        // Update customer
        booking.setCustomer(customer);

        // Remove old booking items
        booking.getItems().clear();

        // Add updated booking items
        request.getItems().forEach(itemRequest -> {

            BookingItem item = new BookingItem();

            item.setBooking(booking);
            item.setGasType(itemRequest.getGasType());
            item.setQuantity(itemRequest.getQuantity());

            booking.getItems().add(item);
        });

        Booking updatedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    @Override
    public BookingResponse assignDriver(Long bookingId, Long driverId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Driver not found"));

        if (!booking.isActive()) {
            throw new IllegalStateException("Booking is inactive");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Driver cannot be assigned in current booking status");
        }

        if (!driver.getActive()) {
            throw new IllegalStateException("Driver is inactive");
        }

        booking.setDriver(driver);

        Booking updatedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    @Override
    public BookingResponse addCylinderToBooking(
            Long bookingId,
            BookingCylinderRequest request) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        if (!booking.isActive()) {
            throw new IllegalStateException("Booking is inactive");
        }

        if (booking.getDriver() == null) {
            throw new IllegalStateException(
                    "Driver must be assigned before loading cylinders");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Cylinders cannot be loaded in current booking status");
        }

        Cylinder cylinder = cylinderRepository
                .findByCylinderNumber(request.getCylinderNumber())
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

        BookingItem matchingItem = booking.getItems()
                .stream()
                .filter(item ->
                        item.getGasType() == cylinder.getGasType())
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Cylinder gas type is not required for this booking"));

        long loadedQuantity =
                bookingCylinderRepository.findByBookingId(bookingId)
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

        BookingCylinder bookingCylinder = new BookingCylinder();

        bookingCylinder.setBooking(booking);
        bookingCylinder.setCylinder(cylinder);

        bookingCylinderRepository.save(bookingCylinder);

        cylinder.setStatus(CylinderStatus.ASSIGNED);
        cylinderRepository.save(cylinder);

        return BookingMapper.toResponse(booking);
    }

    @Override
    public void deactivateBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        booking.setActive(false);

        bookingRepository.save(booking);
    }

    @Override
    public BookingResponse deliverBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        if (!booking.isActive()) {
            throw new IllegalStateException("Booking is inactive");
        }

        if (booking.getDriver() == null) {
            throw new IllegalStateException(
                    "Driver is not assigned to this booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Booking cannot be delivered in current status");
        }

        List<BookingCylinder> bookingCylinders =
                bookingCylinderRepository.findByBookingId(id);

        if (bookingCylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders are assigned to this booking");
        }

        // Check that all required quantities are completely loaded
        for (BookingItem item : booking.getItems()) {

            long loadedQuantity = bookingCylinders.stream()
                    .filter(bookingCylinder ->
                            bookingCylinder.getCylinder()
                                    .getGasType() == item.getGasType())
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

        // Check every loaded cylinder
        for (BookingCylinder bookingCylinder : bookingCylinders) {

            Cylinder cylinder = bookingCylinder.getCylinder();

            if (cylinder.getStatus() != CylinderStatus.ASSIGNED) {
                throw new IllegalStateException(
                        "Cylinder "
                                + cylinder.getCylinderNumber()
                                + " is not assigned to this booking");
            }
        }

        // Move all loaded cylinders to customer
        for (BookingCylinder bookingCylinder : bookingCylinders) {

            Cylinder cylinder = bookingCylinder.getCylinder();

            cylinder.setStatus(CylinderStatus.WITH_CUSTOMER);

            cylinderRepository.save(cylinder);
        }

        booking.setStatus(BookingStatus.DELIVERED);
        booking.setDeliveryDate(java.time.LocalDate.now());

        Booking updatedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }

    @Override
    public BookingResponse returnCylinder(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        if (!booking.isActive()) {
            throw new IllegalStateException("Booking is inactive");
        }

        if (booking.getStatus() != BookingStatus.DELIVERED) {
            throw new IllegalStateException(
                    "Cylinders cannot be returned before delivery");
        }

        // Get all actual cylinders assigned to this booking
        List<BookingCylinder> bookingCylinders =
                bookingCylinderRepository.findByBookingId(id);

        if (bookingCylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders are assigned to this booking");
        }

        // Check all cylinders before changing any status
        for (BookingCylinder bookingCylinder : bookingCylinders) {

            Cylinder cylinder = bookingCylinder.getCylinder();

            if (cylinder.getStatus() != CylinderStatus.WITH_CUSTOMER) {
                throw new IllegalStateException(
                        "Cylinder " + cylinder.getCylinderNumber()
                                + " is not currently with customer");
            }
        }

        // Return all cylinders to stock
        for (BookingCylinder bookingCylinder : bookingCylinders) {

            Cylinder cylinder = bookingCylinder.getCylinder();

            cylinder.setStatus(CylinderStatus.IN_STOCK);

            cylinderRepository.save(cylinder);
        }

        // Close the booking
        booking.setActive(false);

        Booking updatedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }
}