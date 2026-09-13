package com.nandu.gcms.service.impl;

import com.nandu.gcms.dto.request.CylinderRequest;
import com.nandu.gcms.dto.response.CylinderResponse;
import com.nandu.gcms.entity.Cylinder;
import com.nandu.gcms.exception.DuplicateResourceException;
import com.nandu.gcms.exception.ResourceNotFoundException;
import com.nandu.gcms.mapper.CylinderMapper;
import com.nandu.gcms.repository.CylinderRepository;
import com.nandu.gcms.service.CylinderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CylinderServiceImpl implements CylinderService {

    private final CylinderRepository cylinderRepository;

    public CylinderServiceImpl(CylinderRepository cylinderRepository) {
        this.cylinderRepository = cylinderRepository;
    }

    @Override
    public CylinderResponse createCylinder(CylinderRequest request) {

        // Check duplicate cylinder number
        if (cylinderRepository.existsByCylinderNumber(request.getCylinderNumber())) {
            throw new DuplicateResourceException("Cylinder number already exists");
        }

        // Convert DTO to Entity
        Cylinder cylinder = CylinderMapper.toEntity(request);

        // Save
        Cylinder savedCylinder = cylinderRepository.save(cylinder);

        // Return Response DTO
        return CylinderMapper.toResponse(savedCylinder);
    }

    @Override
    public CylinderResponse getCylinderById(Long id) {

        Cylinder cylinder = cylinderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cylinder not found"));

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
    public CylinderResponse updateCylinder(Long id, CylinderRequest request) {

        Cylinder cylinder = cylinderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cylinder not found"));

        // Check duplicate cylinder number
        if (!cylinder.getCylinderNumber().equals(request.getCylinderNumber())
                && cylinderRepository.existsByCylinderNumber(request.getCylinderNumber())) {

            throw new DuplicateResourceException("Cylinder number already exists");
        }

        cylinder.setCylinderNumber(request.getCylinderNumber());
        cylinder.setGasType(request.getGasType());
        cylinder.setStatus(request.getStatus());

        Cylinder updatedCylinder = cylinderRepository.save(cylinder);

        return CylinderMapper.toResponse(updatedCylinder);
    }

    @Override
    public void deactivateCylinder(Long id) {

        Cylinder cylinder = cylinderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cylinder not found"));

        cylinder.setActive(false);

        cylinderRepository.save(cylinder);
    }
}