package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.BookingRequest;
import com.nandu.gcms.dto.response.BookingResponse;
import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.entity.Customer;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.enums.BookingStatus;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.BookingMapper;
import com.nandu.gcms.repository.BookingRepository;
import com.nandu.gcms.repository.CustomerRepository;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.service.BookingService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final CylinderRepository cylinderRepository;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              CustomerRepository customerRepository,
                              CylinderRepository cylinderRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.cylinderRepository = cylinderRepository;
    }

    @Override
    public BookingResponse createBooking(BookingRequest request) {

        // Check if customer exists
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        // Check if cylinder exists
        Cylinder cylinder = cylinderRepository.findById(request.getCylinderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cylinder not found"));

        // Check if customer is active
        if (!customer.getActive()) {
            throw new IllegalStateException("Customer is inactive");
        }

        // Check if cylinder is active
        if (!cylinder.isActive()) {
            throw new IllegalStateException("Cylinder is inactive");
        }

        // Check cylinder availability
        if (cylinder.getStatus() != CylinderStatus.IN_STOCK) {
            throw new IllegalStateException("Cylinder is not available for booking");
        }

        // Create booking
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setCylinder(cylinder);
        booking.setStatus(BookingStatus.PENDING);

        // Update cylinder status
        cylinder.setStatus(CylinderStatus.ASSIGNED);

        // Save changes
        cylinderRepository.save(cylinder);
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

        Cylinder cylinder = cylinderRepository.findById(request.getCylinderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cylinder not found"));

        if (!customer.getActive()) {
            throw new IllegalStateException("Customer is inactive");
        }

        if (!cylinder.isActive()) {
            throw new IllegalStateException("Cylinder is inactive");
        }

        if (cylinder.getStatus() != CylinderStatus.IN_STOCK
                && !cylinder.equals(booking.getCylinder())) {
            throw new IllegalStateException(
                    "Cylinder is not available for booking");
        }

        // Release old cylinder
        Cylinder oldCylinder = booking.getCylinder();

        if (!oldCylinder.equals(cylinder)) {
            oldCylinder.setStatus(CylinderStatus.IN_STOCK);
            cylinder.setStatus(CylinderStatus.ASSIGNED);

            cylinderRepository.save(oldCylinder);
            cylinderRepository.save(cylinder);
        }

        booking.setCustomer(customer);
        booking.setCylinder(cylinder);

        Booking updatedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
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

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Booking cannot be delivered in current status");
        }

        Cylinder cylinder = booking.getCylinder();

        if (cylinder.getStatus() != CylinderStatus.ASSIGNED) {
            throw new IllegalStateException(
                    "Cylinder is not assigned to this booking");
        }

        booking.setStatus(BookingStatus.DELIVERED);

        booking.setDeliveryDate(java.time.LocalDate.now());

        cylinder.setStatus(CylinderStatus.WITH_CUSTOMER);

        cylinderRepository.save(cylinder);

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
                    "Cylinder cannot be returned before delivery");
        }

        Cylinder cylinder = booking.getCylinder();

        if (cylinder.getStatus() != CylinderStatus.WITH_CUSTOMER) {
            throw new IllegalStateException(
                    "Cylinder is not currently with customer");
        }

        cylinder.setStatus(CylinderStatus.IN_STOCK);

        booking.setActive(false);

        cylinderRepository.save(cylinder);

        Booking updatedBooking = bookingRepository.save(booking);

        return BookingMapper.toResponse(updatedBooking);
    }
}