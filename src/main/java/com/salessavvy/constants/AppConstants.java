package com.salessavvy.constants;

/**
 * Application-wide constants for Sales Savvy E-Commerce Platform
 * Contains all the constant values used throughout the application
 */
public final class AppConstants {
    
    // Prevent instantiation
    private AppConstants() {}
    
    // JWT Constants
    public static final String JWT_SECRET = "mySecretKey";
    public static final long JWT_EXPIRATION_MS = 86400000; // 24 hours
    
    // User Roles
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";
    
    // API Paths
    public static final String API_BASE_PATH = "/api";
    public static final String AUTH_PATH = "/api/auth";
    public static final String ADMIN_PATH = "/api/admin";
    public static final String CUSTOMER_PATH = "/api/customer";
    public static final String PUBLIC_PATH = "/api/public";
    
    // Default User Credentials
    public static final String DEFAULT_ADMIN_EMAIL = "admin@gmail.com";
    public static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";
    
    // Pagination Defaults
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int DEFAULT_PAGE_NUMBER = 0;
    
    // Product/Order Status
    public static final String ORDER_STATUS_PENDING = "PENDING";
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";
    
    // Validation Messages
    public static final String VALIDATION_EMAIL_REQUIRED = "Email is required";
    public static final String VALIDATION_PASSWORD_REQUIRED = "Password is required";
    public static final String VALIDATION_NAME_REQUIRED = "Name is required";
    public static final String VALIDATION_EMAIL_INVALID = "Invalid email format";
    public static final String VALIDATION_PASSWORD_MIN_LENGTH = "Password must be at least 6 characters";
    public static final String ERROR_VALIDATION_FAILED = "Validation failed";
    
    // Error Messages
    public static final String ERROR_USER_NOT_FOUND = "User not found";
    public static final String ERROR_PRODUCT_NOT_FOUND = "Product not found";
    public static final String ERROR_CATEGORY_NOT_FOUND = "Category not found";
    public static final String ERROR_ORDER_NOT_FOUND = "Order not found";
    public static final String ERROR_UNAUTHORIZED = "Unauthorized access";
    public static final String ERROR_INVALID_CREDENTIALS = "Invalid email or password";
    public static final String ERROR_EMAIL_ALREADY_EXISTS = "Email already exists";
    
    // Success Messages
    public static final String SUCCESS_REGISTRATION = "User registered successfully";
    public static final String SUCCESS_LOGIN = "Login successful";
    public static final String SUCCESS_ORDER_PLACED = "Order placed successfully";
    public static final String SUCCESS_PRODUCT_ADDED = "Product added successfully";
    public static final String SUCCESS_PRODUCT_UPDATED = "Product updated successfully";
    public static final String SUCCESS_PRODUCT_DELETED = "Product deleted successfully";
}
