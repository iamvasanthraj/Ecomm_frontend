package com.salessavvy.service;

import com.salessavvy.dto.admin.ProductDto;
import com.salessavvy.entity.Product;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PublicProductService {

    private final ProductRepository productRepository;

    public PublicProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDto> list() {
        return productRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    public ProductDto get(Long id) {
        Product p = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        if (!p.isActive()) throw new NotFoundException("Product not found");
        return toDto(p);
    }

    public List<ProductDto> search(String query) {
        if (query == null || query.isBlank()) return list();
        return productRepository.searchActive(query.trim()).stream().map(this::toDto).toList();
    }

    private ProductDto toDto(Product p) {
        ProductDto dto = new ProductDto();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setPrice(p.getPrice());
        dto.setStock(p.getStock());
        dto.setImageUrl(p.getImageUrl());
        dto.setTags(p.getTags());
        dto.setActive(p.isActive());
        if (p.getCategory() != null) {
            dto.setCategoryId(p.getCategory().getId());
            dto.setCategoryName(p.getCategory().getName());
        }
        return dto;
    }
}

