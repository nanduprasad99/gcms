package com.nandu.gcms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "refill_cylinders")
public class RefillCylinder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "refill_id", nullable = false)
    private Refill refill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cylinder_id", nullable = false)
    private Cylinder cylinder;

    public RefillCylinder() {
    }

    public Long getId() {
        return id;
    }

    public Refill getRefill() {
        return refill;
    }

    public void setRefill(Refill refill) {
        this.refill = refill;
    }

    public Cylinder getCylinder() {
        return cylinder;
    }

    public void setCylinder(Cylinder cylinder) {
        this.cylinder = cylinder;
    }
}