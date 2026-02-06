package com.salessavvy.service.admin;

import com.salessavvy.dto.customer.OrderDto;
import com.salessavvy.dto.customer.OrderItemDto;
import com.salessavvy.dto.admin.UpdateOrderStatusRequest;
import com.salessavvy.entity.Order;
import com.salessavvy.entity.OrderStatus;
import com.salessavvy.exception.BadRequestException;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class AdminOrderService {
    private final OrderRepository orderRepository;

    public AdminOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listAll() {
        return orderRepository.findAll().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public OrderDto updateStatus(Long id, UpdateOrderStatusRequest req) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Order not found"));
        o.setStatus(parseStatus(req.getStatus()));
        return toDto(orderRepository.save(o));
    }

    private OrderStatus parseStatus(String status) {
        try {
            return OrderStatus.valueOf(status.trim().toUpperCase());
        } catch (Exception e) {
            throw new BadRequestException("Invalid status");
        }
    }

    private OrderDto toDto(Order o) {
        OrderDto dto = new OrderDto();
        dto.setId(o.getId());
        dto.setTotalAmount(o.getTotalAmount());
        dto.setStatus(o.getStatus().name());
        dto.setPaymentStatus(o.getPaymentStatus().name());
        dto.setCreatedAt(o.getCreatedAt());
        dto.setItems(o.getItems().stream().map(oi -> {
            OrderItemDto i = new OrderItemDto();
            i.setProductId(oi.getProduct().getId());
            i.setProductName(oi.getProduct().getName());
            i.setQuantity(oi.getQuantity());
            i.setPrice(oi.getPrice());
            return i;
        }).toList());
        return dto;
    }
}

