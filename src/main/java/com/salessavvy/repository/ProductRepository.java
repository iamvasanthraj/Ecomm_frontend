package com.salessavvy.repository;

import com.salessavvy.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByIsActiveTrue();

    @Query("""
            select p from Product p
            where p.isActive = true
              and (
                   lower(p.name) like lower(concat('%', :q, '%'))
                or lower(p.description) like lower(concat('%', :q, '%'))
                or lower(p.tags) like lower(concat('%', :q, '%'))
              )
            """)
    List<Product> searchActive(@Param("q") String query);
}

