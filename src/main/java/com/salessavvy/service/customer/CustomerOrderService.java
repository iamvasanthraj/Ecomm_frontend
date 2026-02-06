package com.salessavvy.service.customer;

import com.salessavvy.dto.customer.OrderDto;
import com.salessavvy.dto.customer.OrderItemDto;
import com.salessavvy.entity.*;
import com.salessavvy.exception.BadRequestException;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.CartItemRepository;
import com.salessavvy.repository.OrderRepository;
import com.salessavvy.repository.ProductRepository;
import com.salessavvy.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerOrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CustomerCartService customerCartService;

    public CustomerOrderService(
            OrderRepository orderRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            CustomerCartService customerCartService
    ) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.customerCartService = customerCartService;
    }

    @Transactional
    public OrderDto placeOrder(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        List<CartItem> cart = cartItemRepository.findByUser(u);
        if (cart.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // validate + compute
        double total = 0.0;
        for (CartItem ci : cart) {
            Product p = ci.getProduct();
            if (!p.isActive()) throw new BadRequestException("Inactive product in cart: " + p.getName());
            if (ci.getQuantity() > p.getStock()) throw new BadRequestException("Insufficient stock for: " + p.getName());
            total += ci.getQuantity() * p.getPrice();
        }

        Order order = new Order();
        order.setUser(u);
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.UNPAID);

        for (CartItem ci : cart) {
            Product p = ci.getProduct();
            // decrement stock
            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(p.getPrice());
            order.getItems().add(oi);
        }

        Order saved = orderRepository.save(order);
        customerCartService.clearCart(userId);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listMyOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getMyOrder(Long userId, Long orderId) {
        Order o = orderRepository.findByIdAndUserId(orderId, userId).orElseThrow(() -> new NotFoundException("Order not found"));
        return toDto(o);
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

