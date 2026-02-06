package com.salessavvy.controller.publicapi;

import com.salessavvy.dto.admin.ProductDto;
import com.salessavvy.service.PublicProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class PublicProductController {

    private final PublicProductService publicProductService;

    public PublicProductController(PublicProductService publicProductService) {
        this.publicProductService = publicProductService;
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> list() {
        return ResponseEntity.ok(publicProductService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(publicProductService.get(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDto>> search(@RequestParam(name = "query", required = false) String query) {
        return ResponseEntity.ok(publicProductService.search(query));
    }
}

