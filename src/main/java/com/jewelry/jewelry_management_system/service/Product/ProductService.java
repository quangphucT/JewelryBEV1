package com.jewelry.jewelry_management_system.service.Product;

import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import com.jewelry.jewelry_management_system.entity.for_product.*;
import com.jewelry.jewelry_management_system.exception.NotFoundException;
import com.jewelry.jewelry_management_system.model.Product.CreateProductRequest;
import com.jewelry.jewelry_management_system.model.Product.ProductVariantRequest;
import com.jewelry.jewelry_management_system.model.Product.UpdateProductRequest;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.Product.CategoryRepository;
import com.jewelry.jewelry_management_system.repository.Product.ColorRepository;
import com.jewelry.jewelry_management_system.repository.Product.ProductRepository;
import com.jewelry.jewelry_management_system.repository.Product.SizeRepository;
import com.jewelry.jewelry_management_system.service.Authentication.AuthenticationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ProductService {
    @Autowired
    ProductRepository productRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    ColorRepository colorRepository;
    @Autowired
    SizeRepository sizeRepository;
    @Autowired
    AuthenticationService authenticationService;
     public void createNewProduct(CreateProductRequest createProductRequest){
            Product product = new Product();
         User createdBy = authenticationService.getCurrentAccount();
            product.setCreatedBy(createdBy);
         product.setDescription(createProductRequest.getDescription());
         product.setMainImage(createProductRequest.getMainImage());
         product.setName(createProductRequest.getName());
         List<SubImages> subImages = new ArrayList<>();
         if(createProductRequest.getSubImages() != null){
             for(String img : createProductRequest.getSubImages()){
                 SubImages sub = new SubImages();
                 sub.setImage_url(img);
                 sub.setProduct(product);
                 subImages.add(sub);
             }
         }
         product.setSubImages(subImages);
         Category category = categoryRepository.findById(createProductRequest.getCategoryId())
                 .orElseThrow(() -> new RuntimeException("Category not found"));
         product.setCategory(category);
         List<ProductVariant>  productVariants = new ArrayList<>();
         for(ProductVariantRequest productVariantRequest : createProductRequest.getProductVariantRequests()){
             ProductVariant productVariant = new ProductVariant();
              productVariant.setPrice(productVariantRequest.getPrice());
              productVariant.setProduct(product);
             product.setCategory(category);
             Color color = colorRepository.findById(productVariantRequest.getColorId())
                     .orElseThrow(() -> new RuntimeException("Color not found"));
              productVariant.setColor(color);
             Size size = sizeRepository.findById(productVariantRequest.getSizeId())
                     .orElseThrow(() -> new RuntimeException("Size not found"));
             productVariant.setSize(size);
              Inventory inventory = new Inventory();
              inventory.setQuantity(productVariantRequest.getQuantity());
              productVariant.setInventory(inventory);
              inventory.setProductVariant(productVariant);

              productVariants.add(productVariant);
         }
         product.setProductVariants(productVariants);
         productRepository.save(product);
     }
     public List<Product> getAllProducts(){
         return productRepository.findAll();
     }
     public List<Product> getAllProductIsDeletedFalse(){
           List<Product> products = productRepository.findAllProductsByIsDeletedFalse();
           return products;
     }
     public void deleteProduct(UUID productId){
         Product product = productRepository.findById(productId)
                 .orElseThrow(() -> new NotFoundException("Product not found") {
                 });
         product.setIsDeleted(true);
         productRepository.save(product);
     }
     public void updateProduct(UUID productId, UpdateProductRequest updateProductRequest){
         Product product = productRepository.findById(productId)
                 .orElseThrow(() -> new NotFoundException("Product not found") {
                 });

         product.setName(updateProductRequest.getName());
         product.setDescription(updateProductRequest.getDescription());
         product.setMainImage(updateProductRequest.getMainImage());
         Category category = categoryRepository.findById(updateProductRequest.getCategoryIdRequest())
                 .orElseThrow(() -> new NotFoundException("Category not found") {});
         product.setCategory(category);
         productRepository.save(product);
     }
     public void restoreProduct(UUID productId){
         Product product = productRepository.findById(productId)
                 .orElseThrow(() -> new NotFoundException("Product not found") {
                 });
         product.setIsDeleted(false);
         productRepository.save(product);
     }
}
