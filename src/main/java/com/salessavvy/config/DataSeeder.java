package com.salessavvy.config;

import com.salessavvy.entity.Category;
import com.salessavvy.entity.Product;
import com.salessavvy.entity.Role;
import com.salessavvy.entity.User;
import com.salessavvy.repository.CategoryRepository;
import com.salessavvy.repository.ProductRepository;
import com.salessavvy.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    // seeds admin + sample products on first run

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedProducts();
    }

    private void seedAdmin() {
        String email = "admin@gmail.com";
        if (userRepository.existsByEmail(email)) return;

        User admin = new User();
        admin.setName("Admin");
        admin.setEmail(email);
        admin.setPassword("Admin@123");
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        userRepository.save(admin);
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        Category electronics = categoryRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase("Electronics"))
                .findFirst()
                .orElseGet(() -> categoryRepository.save(new Category("Electronics")));

        Category fashion = categoryRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase("Fashion"))
                .findFirst()
                .orElseGet(() -> categoryRepository.save(new Category("Fashion")));

        // Frontend reads images from: sales-savvy-frontend/public/images
        // Add your images as: p01.jpg ... p20.jpg
        List<Product> products = List.of(
                product("Wireless Headphones", "Bluetooth over-ear headphones.", 1499, 25, "/images/p01.jpg", "audio,wireless", electronics),
                product("Smart Watch", "Fitness tracking and notifications.", 1999, 15, "/images/p02.jpg", "watch,fitness", electronics),
                product("Gaming Mouse", "Ergonomic mouse with DPI switch.", 799, 40, "/images/p03.jpg", "mouse,gaming", electronics),
                product("Mechanical Keyboard", "Backlit keyboard, tactile keys.", 2299, 18, "/images/p04.jpg", "keyboard,mechanical", electronics),
                product("USB-C Charger", "Fast charger 30W.", 599, 60, "/images/p05.jpg", "charger,usb-c", electronics),
                product("Bluetooth Speaker", "Portable speaker with bass.", 1299, 30, "/images/p06.jpg", "speaker,audio", electronics),
                product("Laptop Stand", "Adjustable metal stand.", 999, 35, "/images/p07.jpg", "laptop,stand", electronics),
                product("Wireless Earbuds", "Compact earbuds with case.", 1799, 22, "/images/p08.jpg", "earbuds,audio", electronics),
                product("Power Bank", "10000mAh power bank.", 899, 45, "/images/p09.jpg", "powerbank,travel", electronics),
                product("LED Desk Lamp", "Warm/white modes.", 749, 28, "/images/p10.jpg", "lamp,desk", electronics),

                product("Classic T-Shirt", "Cotton t-shirt for daily wear.", 499, 50, "/images/p11.jpg", "tshirt,cotton", fashion),
                product("Denim Jeans", "Regular fit denim jeans.", 1299, 20, "/images/p12.jpg", "jeans,denim", fashion),
                product("Hoodie", "Soft hoodie with pockets.", 1499, 16, "/images/p13.jpg", "hoodie,winter", fashion),
                product("Sneakers", "Everyday sneakers.", 1999, 12, "/images/p14.jpg", "shoes,sneakers", fashion),
                product("Cap", "Adjustable baseball cap.", 299, 70, "/images/p15.jpg", "cap,casual", fashion),
                product("Jacket", "Lightweight jacket.", 1899, 10, "/images/p16.jpg", "jacket,outerwear", fashion),
                product("Backpack", "College backpack 20L.", 999, 25, "/images/p17.jpg", "bag,travel", fashion),
                product("Sunglasses", "UV protected sunglasses.", 699, 35, "/images/p18.jpg", "sunglasses,summer", fashion),
                product("Sports Socks", "Pack of 3 socks.", 249, 80, "/images/p19.jpg", "socks,sports", fashion),
                product("Wallet", "Slim wallet.", 399, 40, "/images/p20.jpg", "wallet,accessories", fashion)
        );

        productRepository.saveAll(products);
    }

    private Product product(String name, String desc, double price, int stock, String imageUrl, String tags, Category category) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setStock(stock);
        p.setImageUrl(imageUrl);
        p.setTags(tags);
        p.setCategory(category);
        p.setActive(true);
        return p;
    }
}

