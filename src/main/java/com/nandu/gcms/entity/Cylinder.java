package com.nandu.gcms.entity;

import com.nandu.gcms.enums.CylinderStatus;
import com.nandu.gcms.enums.GasType;
import jakarta.persistence.*;

@Entity
@Table(name = "cylinders")
public class Cylinder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cylinderNumber;

    @Enumerated(EnumType.STRING)
    private GasType gasType;

    @Enumerated(EnumType.STRING)
    private CylinderStatus status;

    public Cylinder() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCylinderNumber() {
        return cylinderNumber;
    }

    public void setCylinderNumber(String cylinderNumber) {
        this.cylinderNumber = cylinderNumber;
    }

    public GasType getGasType() {
        return gasType;
    }

    public void setGasType(GasType gasType) {
        this.gasType = gasType;
    }

    public CylinderStatus getStatus() {
        return status;
    }

    public void setStatus(CylinderStatus status) {
        this.status = status;
    }
}