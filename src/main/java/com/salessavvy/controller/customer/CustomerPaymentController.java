package com.salessavvy.controller.customer;

import com.salessavvy.dto.customer.PaymentResponse;
import com.salessavvy.service.customer.CustomerPaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/payments")
public class CustomerPaymentController {

    private final CustomerPaymentService paymentService;

    public CustomerPaymentController(CustomerPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay/{orderId}")
    public ResponseEntity<PaymentResponse> pay(@RequestParam Long userId, @PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.mockPay(userId, orderId));
    }
}

