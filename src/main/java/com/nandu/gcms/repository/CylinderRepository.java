package com.nandu.gcms.repository;

import com.nandu.gcms.entity.Cylinder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CylinderRepository extends JpaRepository<Cylinder, Long> {

    Optional<Cylinder> findByCylinderNumber(String cylinderNumber);

}