package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.CylinderRequest;
import com.nandu.gcms.dto.response.CylinderLookupResponse;
import com.nandu.gcms.dto.response.CylinderResponse;
import com.nandu.gcms.entity.Booking;
import com.nandu.gcms.entity.BookingCylinder;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.exception.DuplicateResourceException;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.CylinderMapper;
import com.nandu.gcms.repository.BookingCylinderRepository;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.service.CylinderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CylinderServiceImpl implements CylinderService {

    private final CylinderRepository cylinderRepository;
    private final BookingCylinderRepository bookingCylinderRepository;

    public CylinderServiceImpl(
            CylinderRepository cylinderRepository,
            BookingCylinderRepository bookingCylinderRepository) {

        this.cylinderRepository = cylinderRepository;
        this.bookingCylinderRepository = bookingCylinderRepository;
    }

    @Override
    public CylinderResponse createCylinder(CylinderRequest request) {

        if (cylinderRepository.existsByCylinderNumber(
                request.getCylinderNumber())) {

            throw new DuplicateResourceException(
                    "Cylinder number already exists");
        }

        Cylinder cylinder = CylinderMapper.toEntity(request);

        Cylinder savedCylinder =
                cylinderRepository.save(cylinder);

        return CylinderMapper.toResponse(savedCylinder);
    }

    @Override
    public CylinderResponse getCylinderById(Long id) {

        Cylinder cylinder = cylinderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cylinder not found"));

        return CylinderMapper.toResponse(cylinder);
    }

    @Override
    public List<CylinderResponse> getAllCylinders() {

        return cylinderRepository.findByActiveTrue()
                .stream()
                .map(CylinderMapper::toResponse)
                .toList();
    }

    @Override
    public CylinderResponse updateCylinder(
            Long id,
            CylinderRequest request) {

        Cylinder cylinder = cylinderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cylinder not found"));

        if (!cylinder.getCylinderNumber()
                .equals(request.getCylinderNumber())
                && cylinderRepository.existsByCylinderNumber(
                request.getCylinderNumber())) {

            throw new DuplicateResourceException(
                    "Cylinder number already exists");
        }

        cylinder.setCylinderNumber(
                request.getCylinderNumber());

        cylinder.setGasType(
                request.getGasType());

        cylinder.setStatus(
                request.getStatus());

        Cylinder updatedCylinder =
                cylinderRepository.save(cylinder);

        return CylinderMapper.toResponse(updatedCylinder);
    }

    @Override
    public void deactivateCylinder(Long id) {

        Cylinder cylinder = cylinderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cylinder not found"));

        cylinder.setActive(false);

        cylinderRepository.save(cylinder);
    }

    @Override
    public CylinderLookupResponse lookupCylinder(
            String cylinderNumber) {

        Cylinder cylinder = cylinderRepository
                .findByCylinderNumber(cylinderNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cylinder not found"));

        CylinderLookupResponse response =
                new CylinderLookupResponse();

        response.setCylinderId(cylinder.getId());
        response.setCylinderNumber(
                cylinder.getCylinderNumber());
        response.setGasType(
                cylinder.getGasType());
        response.setStatus(
                cylinder.getStatus());

        if (cylinder.getStatus() == CylinderStatus.WITH_CUSTOMER) {

            List<BookingCylinder> bookingCylinders =
                    bookingCylinderRepository.findAll()
                            .stream()
                            .filter(bookingCylinder ->
                                    bookingCylinder
                                            .getCylinder()
                                            .getId()
                                            .equals(cylinder.getId()))
                            .toList();

            if (!bookingCylinders.isEmpty()) {

                Booking booking =
                        bookingCylinders
                                .get(bookingCylinders.size() - 1)
                                .getBooking();

                if (booking != null
                        && booking.getCustomer() != null) {

                    response.setBookingId(
                            booking.getId());

                    response.setCustomerId(
                            booking.getCustomer().getId());

                    response.setCustomerName(
                            booking.getCustomer()
                                    .getCustomerName());
                }
            }
        }

        return response;
    }
}