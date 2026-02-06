package com.salessavvy.service.customer;

import com.salessavvy.dto.customer.AddToCartRequest;
import com.salessavvy.dto.customer.CartItemDto;
import com.salessavvy.dto.customer.UpdateCartRequest;
import com.salessavvy.entity.CartItem;
import com.salessavvy.entity.Product;
import com.salessavvy.entity.User;
import com.salessavvy.exception.BadRequestException;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.CartItemRepository;
import com.salessavvy.repository.ProductRepository;
import com.salessavvy.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerCartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CustomerCartService(CartItemRepository cartItemRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public List<CartItemDto> getCart(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        return cartItemRepository.findByUser(u).stream().map(this::toDto).toList();
    }

    public List<CartItemDto> add(Long userId, AddToCartRequest req) {
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        Product p = productRepository.findById(req.getProductId()).orElseThrow(() -> new NotFoundException("Product not found"));
        if (!p.isActive()) throw new NotFoundException("Product not found");
        if (p.getStock() <= 0) throw new BadRequestException("Out of stock");

        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, p.getId())
                .orElseGet(() -> new CartItem(u, p, 0));
        int newQty = item.getQuantity() + req.getQuantity();
        if (newQty > p.getStock()) throw new BadRequestException("Quantity exceeds available stock");
        item.setQuantity(newQty);
        cartItemRepository.save(item);
        return getCart(userId);
    }

    public List<CartItemDto> update(Long userId, UpdateCartRequest req) {
        Product p = productRepository.findById(req.getProductId()).orElseThrow(() -> new NotFoundException("Product not found"));
        if (!p.isActive()) throw new NotFoundException("Product not found");

        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, p.getId())
                .orElseThrow(() -> new NotFoundException("Cart item not found"));
        if (req.getQuantity() > p.getStock()) throw new BadRequestException("Quantity exceeds available stock");
        item.setQuantity(req.getQuantity());
        cartItemRepository.save(item);
        return getCart(userId);
    }

    public List<CartItemDto> remove(Long userId, Long productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
        return getCart(userId);
    }

    public void clearCart(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        cartItemRepository.deleteAll(cartItemRepository.findByUser(u));
    }

    private CartItemDto toDto(CartItem item) {
        CartItemDto dto = new CartItemDto();
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setPrice(item.getProduct().getPrice());
        dto.setStock(item.getProduct().getStock());
        dto.setImageUrl(item.getProduct().getImageUrl());
        dto.setQuantity(item.getQuantity());
        dto.setLineTotal(item.getQuantity() * item.getProduct().getPrice());
        return dto;
    }
}

