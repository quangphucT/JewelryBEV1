package com.jewelry.jewelry_management_system.repository.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Category findByName(String name);
    List<Category> findCategoriesByIsDeletedFalse();
}
