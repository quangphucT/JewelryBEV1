package com.jewelry.jewelry_management_system.api.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Size;
import com.jewelry.jewelry_management_system.model.Product.CreateSizeRequest;
import com.jewelry.jewelry_management_system.service.Product.SizeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/")
@CrossOrigin("*")
@SecurityRequirement(name = "api")
public class SizeAPI {
    @Autowired
    SizeService sizeService;
    @PostMapping("size")
    public ResponseEntity createNewSize(@Valid @RequestBody CreateSizeRequest size){
        sizeService.createNewSize(size.getSize());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Size created successfully");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @GetMapping("sizes")
    public ResponseEntity getAllSize(){
        List<Size> sizes = sizeService.getAllSize();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sizes", sizes);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
