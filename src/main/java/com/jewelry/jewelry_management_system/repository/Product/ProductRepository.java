package com.jewelry.jewelry_management_system.repository.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
//    Derived Query Method (Query tạo từ tên method)
      List<Product> findAllProductsByIsDeletedFalse();
}
