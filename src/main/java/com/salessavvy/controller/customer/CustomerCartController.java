package com.salessavvy.controller.customer;

import com.salessavvy.dto.customer.AddToCartRequest;
import com.salessavvy.dto.customer.CartItemDto;
import com.salessavvy.dto.customer.UpdateCartRequest;
import com.salessavvy.service.customer.CustomerCartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/cart")
public class CustomerCartController {

    private final CustomerCartService cartService;

    public CustomerCartController(CustomerCartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<List<CartItemDto>> getCart(@RequestParam Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<List<CartItemDto>> add(@RequestParam Long userId, @Valid @RequestBody AddToCartRequest req) {
        return ResponseEntity.ok(cartService.add(userId, req));
    }

    @PutMapping("/update")
    public ResponseEntity<List<CartItemDto>> update(@RequestParam Long userId, @Valid @RequestBody UpdateCartRequest req) {
        return ResponseEntity.ok(cartService.update(userId, req));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<List<CartItemDto>> remove(@RequestParam Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.remove(userId, productId));
    }
}

