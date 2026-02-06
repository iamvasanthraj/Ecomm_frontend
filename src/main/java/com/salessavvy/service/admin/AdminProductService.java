package com.salessavvy.service.admin;

import com.salessavvy.dto.admin.ProductDto;
import com.salessavvy.dto.admin.ProductRequest;
import com.salessavvy.entity.Category;
import com.salessavvy.entity.Product;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.CategoryRepository;
import com.salessavvy.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public AdminProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<ProductDto> list() {
        return productRepository.findAll().stream().map(this::toDto).toList();
    }

    public ProductDto get(Long id) {
        return toDto(productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found")));
    }

    public ProductDto create(ProductRequest req) {
        Product p = new Product();
        apply(p, req);
        return toDto(productRepository.save(p));
    }

    public ProductDto update(Long id, ProductRequest req) {
        Product p = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        apply(p, req);
        return toDto(productRepository.save(p));
    }

    public void delete(Long id) {
        Product p = productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        // soft delete
        p.setActive(false);
        productRepository.save(p);
    }

    private void apply(Product p, ProductRequest req) {
        p.setName(req.getName().trim());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setImageUrl(req.getImageUrl());
        p.setTags(req.getTags());
        p.setActive(req.getIsActive() == null || req.getIsActive());

        if (req.getCategoryId() != null) {
            Category c = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new NotFoundException("Category not found"));
            p.setCategory(c);
        } else {
            p.setCategory(null);
        }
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

