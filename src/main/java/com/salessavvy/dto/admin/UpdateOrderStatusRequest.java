package com.salessavvy.dto.admin;

import jakarta.validation.constraints.NotBlank;

public class UpdateOrderStatusRequest {
    @NotBlank
    private String status; // PENDING/APPROVED/SHIPPED/DELIVERED/CANCELLED

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

