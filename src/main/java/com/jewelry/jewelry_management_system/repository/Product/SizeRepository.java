package com.jewelry.jewelry_management_system.repository.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SizeRepository extends JpaRepository<Size, UUID> {
    Size findBySize(Integer size);
    List<Size> findSizesByIsDeletedFalse();
}
