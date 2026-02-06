package com.salessavvy.service.customer;

import com.salessavvy.dto.customer.PaymentResponse;
import com.salessavvy.entity.*;
import com.salessavvy.exception.BadRequestException;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.OrderRepository;
import com.salessavvy.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CustomerPaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public CustomerPaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse mockPay(Long userId, Long orderId) {
        Order o = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (o.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("Order is already paid");
        }

        // Mock payment success
        o.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(o);

        Payment p = new Payment();
        p.setOrderId(o.getId());
        p.setPaymentProvider("MOCK");
        p.setTransactionId("MOCK-" + UUID.randomUUID());
        p.setStatus(PaymentResultStatus.SUCCESS);
        Payment saved = paymentRepository.save(p);

        PaymentResponse resp = new PaymentResponse();
        resp.setOrderId(saved.getOrderId());
        resp.setPaymentProvider(saved.getPaymentProvider());
        resp.setTransactionId(saved.getTransactionId());
        resp.setStatus(saved.getStatus().name());
        resp.setCreatedAt(saved.getCreatedAt());
        return resp;
    }
}

