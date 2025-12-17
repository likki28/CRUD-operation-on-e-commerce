package com.telusko.springecom.service;


import com.telusko.springecom.model.Product;
import com.telusko.springecom.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {


    @Autowired
    private ProductRepo productRepo;




    public List<Product> getAllProducts() {
        return productRepo.findAll();




    }

    public Product getProductById(int id) {
        return productRepo.findById(id).orElseThrow(()-> new RuntimeException("Product not found"));

    }

    public Product addProduct(Product product, MultipartFile image) throws IOException {

        product.setImageName(image.getOriginalFilename());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());
        return productRepo.save(product);



    }

    public Product updateProductById(int id, Product product, MultipartFile imageFile) throws IOException {

        Product updatedProduct =productRepo.findById(id).orElseThrow(()->new RuntimeException("product not found"));

        updatedProduct.setName(product.getName());
        updatedProduct.setPrice(product.getPrice());
        updatedProduct.setDescription(product.getDescription());
        updatedProduct.setBrand(product.getBrand());
        updatedProduct.setPrice(product.getPrice());
        updatedProduct.setCategory(product.getCategory());
        updatedProduct.setReleaseDate(product.getReleaseDate());
        updatedProduct.setProductAvailable(product.isProductAvailable());
        updatedProduct.setStockQuantity(product.getStockQuantity());
        if (imageFile != null && !imageFile.isEmpty()) {
            updatedProduct.setImageName(imageFile.getOriginalFilename());
            updatedProduct.setImageType(imageFile.getContentType());
            updatedProduct.setImageData(imageFile.getBytes());
        }


        productRepo.save(updatedProduct);

        return updatedProduct;

    }

    public void deleteProduct(int id) {

        productRepo.deleteById(id);
    }

    public List<Product> searchProducts(String keyword) {

        return productRepo.searchProducts(keyword);
    }
}
