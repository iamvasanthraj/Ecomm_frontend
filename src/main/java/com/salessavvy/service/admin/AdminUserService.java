package com.salessavvy.service.admin;

import com.salessavvy.dto.admin.CreateUserRequest;
import com.salessavvy.dto.admin.UpdateUserRequest;
import com.salessavvy.dto.admin.UserDto;
import com.salessavvy.entity.Role;
import com.salessavvy.entity.User;
import com.salessavvy.exception.BadRequestException;
import com.salessavvy.exception.NotFoundException;
import com.salessavvy.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDto> list() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    public UserDto get(Long id) {
        return toDto(userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found")));
    }

    public UserDto getByEmail(String email) {
        return toDto(userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found")));
    }

    public UserDto create(CreateUserRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already exists");
        }
        Role role = parseRole(req.getRole());

        User u = new User();
        u.setName(req.getName().trim());
        u.setEmail(email);
        u.setPassword(req.getPassword());
        u.setRole(role);
        u.setActive(req.getIsActive() == null || req.getIsActive());

        return toDto(userRepository.save(u));
    }

    public UserDto update(Long id, UpdateUserRequest req) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        String email = req.getEmail().trim().toLowerCase();
        if (!u.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already exists");
        }
        u.setName(req.getName().trim());
        u.setEmail(email);
        if (req.getRole() != null && !req.getRole().isBlank()) {
            u.setRole(parseRole(req.getRole()));
        }
        if (req.getIsActive() != null) {
            u.setActive(req.getIsActive());
        }
        return toDto(userRepository.save(u));
    }

    public void delete(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        // Soft delete
        u.setActive(false);
        userRepository.save(u);
    }

    private UserDto toDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setName(u.getName());
        dto.setEmail(u.getEmail());
        dto.setRole(u.getRole().name());
        dto.setActive(u.isActive());
        dto.setCreatedAt(u.getCreatedAt());
        return dto;
    }

    private Role parseRole(String role) {
        if (role == null) throw new BadRequestException("Role is required");
        try {
            return Role.valueOf(role.trim().toUpperCase());
        } catch (Exception e) {
            throw new BadRequestException("Invalid role. Use ADMIN or CUSTOMER");
        }
    }
}

