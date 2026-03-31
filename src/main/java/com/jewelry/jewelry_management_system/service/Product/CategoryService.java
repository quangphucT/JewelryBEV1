package com.jewelry.jewelry_management_system.service.Product;

import com.jewelry.jewelry_management_system.entity.for_product.Category;
import com.jewelry.jewelry_management_system.exception.DuplicationException;
import com.jewelry.jewelry_management_system.repository.Product.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    CategoryRepository categoryRepository;
    public void createNewCategory(String categoryName) {
        Category category = categoryRepository.findByName(categoryName);
        if (category == null) {
            category = new Category();
            category.setName(categoryName);
            categoryRepository.save(category);
        }else{
            throw new DuplicationException("Category name already exists");
        }
    }
    public List<Category> getAllCategories() {
        return categoryRepository.findCategoriesByIsDeletedFalse();
    }
}
