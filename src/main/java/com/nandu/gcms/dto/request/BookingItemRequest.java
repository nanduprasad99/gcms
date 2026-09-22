package com.nandu.gcms.dto.request;

import com.nandu.gcms.enums.GasType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookingItemRequest {

    @NotNull
    private GasType gasType;

    @NotNull
    @Min(1)
    private Integer quantity;

    public BookingItemRequest() {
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