package com.salessavvy.service.admin;

import com.salessavvy.dto.admin.CategoryDto;
import com.salessavvy.dto.admin.CategoryRequest;
import com.salessavvy.entity.Category;
import com.salessavvy.exception.BadRequestException;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminCategoryService {
    private final CategoryRepository categoryRepository;

    public AdminCategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> list() {
        return categoryRepository.findAll().stream().map(this::toDto).toList();
    }

    public CategoryDto get(Long id) {
        return toDto(categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category not found")));
    }

    public CategoryDto create(CategoryRequest req) {
        if (categoryRepository.existsByNameIgnoreCase(req.getName().trim())) {
            throw new BadRequestException("Category already exists");
        }
        Category c = new Category(req.getName().trim());
        return toDto(categoryRepository.save(c));
    }

    public CategoryDto update(Long id, CategoryRequest req) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category not found"));
        c.setName(req.getName().trim());
        return toDto(categoryRepository.save(c));
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new NotFoundException("Category not found");
        }
        categoryRepository.deleteById(id);
    }

    private CategoryDto toDto(Category c) {
        CategoryDto dto = new CategoryDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        return dto;
    }
}

