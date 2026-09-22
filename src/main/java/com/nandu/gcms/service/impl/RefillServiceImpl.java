package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.RefillRequest;
import com.nandu.gcms.dto.response.RefillResponse;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.entity.Driver;
import com.nandu.gcms.entity.Refill;
import com.nandu.gcms.entity.RefillCylinder;
import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.RefillStatus;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.RefillMapper;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.repository.DriverRepository;
import com.nandu.gcms.repository.RefillCylinderRepository;
import com.nandu.gcms.repository.RefillRepository;
import com.nandu.gcms.service.RefillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RefillServiceImpl implements RefillService {

    private final RefillRepository refillRepository;
    private final RefillCylinderRepository refillCylinderRepository;
    private final CylinderRepository cylinderRepository;
    private final DriverRepository driverRepository;

    public RefillServiceImpl(
            RefillRepository refillRepository,
            RefillCylinderRepository refillCylinderRepository,
            CylinderRepository cylinderRepository,
            DriverRepository driverRepository) {

        this.refillRepository = refillRepository;
        this.refillCylinderRepository = refillCylinderRepository;
        this.cylinderRepository = cylinderRepository;
        this.driverRepository = driverRepository;
    }

    @Override
    @Transactional
    public RefillResponse createRefill(RefillRequest request) {

        Driver driver = driverRepository.findById(request.getDriverId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Driver not found"));

        if (!driver.getActive()) {
            throw new IllegalStateException("Driver is inactive");
        }

        if (request.getCylinderNumbers() == null
                || request.getCylinderNumbers().isEmpty()) {
            throw new IllegalStateException(
                    "At least one cylinder is required");
        }

        Set<String> uniqueCylinderNumbers =
                new HashSet<>(request.getCylinderNumbers());

        if (uniqueCylinderNumbers.size()
                != request.getCylinderNumbers().size()) {

            throw new IllegalStateException(
                    "Duplicate cylinder numbers are not allowed");
        }

        Refill refill = new Refill();
        refill.setDriver(driver);
        refill.setStatus(RefillStatus.CREATED);

        Refill savedRefill = refillRepository.save(refill);

        List<RefillCylinder> refillCylinders = new ArrayList<>();

        for (String cylinderNumber : request.getCylinderNumbers()) {

            Cylinder cylinder = cylinderRepository
                    .findByCylinderNumber(cylinderNumber)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Cylinder not found: " + cylinderNumber));

            if (!cylinder.isActive()) {
                throw new IllegalStateException(
                        "Cylinder is inactive: " + cylinderNumber);
            }

            if (cylinder.getStatus() != CylinderStatus.EMP_STOCK) {
                throw new IllegalStateException(
                        "Cylinder is not in empty stock: "
                                + cylinderNumber);
            }

            boolean alreadyInActiveRefill =
                    refillCylinderRepository
                            .existsByCylinderIdAndRefill_StatusIn(
                                    cylinder.getId(),
                                    List.of(
                                            RefillStatus.CREATED,
                                            RefillStatus.LOADED_FOR_REFILL
                                    ));

            if (alreadyInActiveRefill) {
                throw new IllegalStateException(
                        "Cylinder is already assigned to an active refill: "
                                + cylinderNumber);
            }

            RefillCylinder refillCylinder = new RefillCylinder();
            refillCylinder.setRefill(savedRefill);
            refillCylinder.setCylinder(cylinder);

            refillCylinders.add(refillCylinder);
        }

        refillCylinderRepository.saveAll(refillCylinders);

        return RefillMapper.toResponse(
                savedRefill,
                refillCylinders);
    }

    @Override
    public List<RefillResponse> getAllRefills() {

        return refillRepository.findAll()
                .stream()
                .map(refill -> RefillMapper.toResponse(
                        refill,
                        refillCylinderRepository
                                .findByRefillId(refill.getId())))
                .toList();
    }

    @Override
    public RefillResponse getRefillById(Long refillId) {

        Refill refill = refillRepository.findById(refillId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Refill not found"));

        List<RefillCylinder> cylinders =
                refillCylinderRepository.findByRefillId(refillId);

        return RefillMapper.toResponse(refill, cylinders);
    }

    @Override
    @Transactional
    public RefillResponse markLoadedForRefill(Long refillId) {

        Refill refill = refillRepository.findById(refillId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Refill not found"));

        if (refill.getStatus() != RefillStatus.CREATED) {
            throw new IllegalStateException(
                    "Refill is not in CREATED status");
        }

        List<RefillCylinder> cylinders =
                refillCylinderRepository.findByRefillId(refillId);

        if (cylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders found in refill");
        }

        refill.setStatus(RefillStatus.LOADED_FOR_REFILL);

        Refill updatedRefill =
                refillRepository.save(refill);

        return RefillMapper.toResponse(
                updatedRefill,
                cylinders);
    }

    @Override
    @Transactional
    public RefillResponse completeRefill(Long refillId) {

        Refill refill = refillRepository.findById(refillId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Refill not found"));

        if (refill.getStatus() != RefillStatus.LOADED_FOR_REFILL) {
            throw new IllegalStateException(
                    "Refill is not loaded for refill");
        }

        List<RefillCylinder> cylinders =
                refillCylinderRepository.findByRefillId(refillId);

        if (cylinders.isEmpty()) {
            throw new IllegalStateException(
                    "No cylinders found in refill");
        }

        for (RefillCylinder refillCylinder : cylinders) {

            Cylinder cylinder = refillCylinder.getCylinder();

            if (cylinder.getStatus() != CylinderStatus.EMP_STOCK) {
                throw new IllegalStateException(
                        "Cylinder is not in empty stock: "
                                + cylinder.getCylinderNumber());
            }

            cylinder.setStatus(CylinderStatus.IN_STOCK);
            cylinderRepository.save(cylinder);
        }

        refill.setStatus(RefillStatus.COMPLETED);

        Refill updatedRefill =
                refillRepository.save(refill);

        return RefillMapper.toResponse(
                updatedRefill,
                cylinders);
    }
}