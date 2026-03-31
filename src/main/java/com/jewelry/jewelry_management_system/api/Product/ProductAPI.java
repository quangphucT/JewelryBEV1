package com.jewelry.jewelry_management_system.api.Product;
import com.jewelry.jewelry_management_system.entity.for_product.Product;
import com.jewelry.jewelry_management_system.model.Product.CreateProductRequest;
import com.jewelry.jewelry_management_system.model.Product.UpdateProductRequest;
import com.jewelry.jewelry_management_system.service.Product.ProductService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/")
@CrossOrigin("*")
@SecurityRequirement(name = "api")
public class ProductAPI {
    @Autowired
    ProductService productService;
    @PostMapping("create-product")
    public ResponseEntity createProduct(@Valid @RequestBody CreateProductRequest createProductRequest) {
        productService.createNewProduct(createProductRequest);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Product created successfully");
        return ResponseEntity.ok(response);
    }
    @GetMapping("full-products")
    public ResponseEntity fullProduct() {
       List<Product> products =  productService.getAllProducts();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Get all products successfully");
        response.put("data", products);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("deleteProduct/{productId}")
    public ResponseEntity deleteProduct(@PathVariable("productId") UUID productId) {
            Map<String, Object> response = new LinkedHashMap<>();
            productService.deleteProduct(productId);
            response.put("message", "Product deleted successfully");
            return ResponseEntity.ok(response);
    }
    @GetMapping("fullActive-product")
    public ResponseEntity fullActiveProduct() {
        List<Product> products =  productService.getAllProductIsDeletedFalse();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Get all products successfully");
        response.put("data", products);
        return ResponseEntity.ok(response);
    }
    @PutMapping("updateProduct/{productId}")
    public ResponseEntity updateProduct(@Valid @RequestBody UpdateProductRequest updateProductRequest, @PathVariable("productId") UUID productId){
           productService.updateProduct(productId, updateProductRequest);
           Map<String, Object> response = new LinkedHashMap<>();
           response.put("message", "Product updated successfully");
           return ResponseEntity.ok(response);
    }
    @PutMapping("product-restoration/{productId}")
    public ResponseEntity productRestoration(@PathVariable("productId") UUID productId){
        productService.restoreProduct(productId);
         Map<String, Object> response = new LinkedHashMap<>();
         response.put("message", "Product restoration successfully");
         return ResponseEntity.ok(response);
    }

}
