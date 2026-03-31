package com.jewelry.jewelry_management_system.api.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Color;
import com.jewelry.jewelry_management_system.model.Product.CreateColorRequest;
import com.jewelry.jewelry_management_system.service.Product.ColorService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
public class ColorAPI {
    @Autowired
    ColorService colorService;
    @PostMapping("color")
    public ResponseEntity<?> createNewColor(@Valid @RequestBody CreateColorRequest color) {
        colorService.createNewColor(color.getColor());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Color created successfully");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @GetMapping("colors")
    public ResponseEntity<?> getColors() {
        List<Color> colors = colorService.getAllColors();
        Map<String, Object> response = new LinkedHashMap<>();



        response.put("colors", colors);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
