package com.salessavvy.controller.admin;

import com.salessavvy.dto.admin.UpdateOrderStatusRequest;
import com.salessavvy.dto.customer.OrderDto;
import com.salessavvy.service.admin.AdminOrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> list() {
        return ResponseEntity.ok(adminOrderService.listAll());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest req) {
        return ResponseEntity.ok(adminOrderService.updateStatus(id, req));
    }
}

