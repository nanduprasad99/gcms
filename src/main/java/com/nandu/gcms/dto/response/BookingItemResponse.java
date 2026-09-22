package com.nandu.gcms.dto.response;

import com.nandu.gcms.enums.GasType;

public class BookingItemResponse {

    private Long id;
    private GasType gasType;
    private Integer quantity;

    public BookingItemResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GasType getGasType() {
        return gasType;
    }

    public void setGasType(GasType gasType) {
        this.gasType = gasType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}