package com.salessavvy.controller.customer;

import com.salessavvy.dto.customer.OrderDto;
import com.salessavvy.service.customer.CustomerOrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/orders")
public class CustomerOrderController {

    private final CustomerOrderService orderService;

    public CustomerOrderController(CustomerOrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public ResponseEntity<OrderDto> place(@RequestParam Long userId) {
        return ResponseEntity.ok(orderService.placeOrder(userId));
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> list(@RequestParam Long userId) {
        return ResponseEntity.ok(orderService.listMyOrders(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> get(@RequestParam Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getMyOrder(userId, id));
    }
}

