package com.jewelry.jewelry_management_system.api.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Category;
import com.jewelry.jewelry_management_system.model.Product.CreateCategoryRequest;
import com.jewelry.jewelry_management_system.service.Product.CategoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/")
@CrossOrigin("*")
@SecurityRequirement(name = "api")
public class CategoryAPI {
    @Autowired
    CategoryService categoryService;
    @PostMapping("category")
    public ResponseEntity createNewCategory(@Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
        categoryService.createNewCategory(createCategoryRequest.getName());
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("message", "Category created successfully");
        return ResponseEntity.ok(map);
    }
    @GetMapping("categories")
    public ResponseEntity getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("categories",categories);
        return ResponseEntity.ok(map);
    }
}
