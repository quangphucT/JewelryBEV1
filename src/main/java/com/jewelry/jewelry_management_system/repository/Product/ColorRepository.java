package com.jewelry.jewelry_management_system.repository.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Color;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ColorRepository extends JpaRepository<Color, UUID> {
    Color findColorByColor(String color);
    List<Color> findColorsByIsDeletedFalse();
}
