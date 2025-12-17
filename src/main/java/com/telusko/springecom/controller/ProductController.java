package com.telusko.springecom.controller;


import com.telusko.springecom.model.Product;
import com.telusko.springecom.service.ProductService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts(){

        return new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);

    }

    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id){
        Product product=productService.getProductById(id);

        if(product!=null){
            return ResponseEntity.ok(product);
        }else{

            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }




    }


    @GetMapping("/product/{productId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId){
        Product product=productService.getProductById(productId);
            byte[] imageData=product.getImageData();
            return ResponseEntity.status(HttpStatus.OK).body(imageData);



    }

    @PutMapping("/product/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable int id, @RequestPart Product product, @RequestPart MultipartFile imageFile) throws IOException {

        Product pro=productService.updateProductById(id,product,imageFile);

        return ResponseEntity.ok(pro);


    }



    @PostMapping("/product")
    public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile imageFile){

        Product savedProduct= null;
        try {
            savedProduct = productService.addProduct(product, imageFile);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }





    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable int id){

        Product product=productService.getProductById(id);
        if(product!=null){
            productService.deleteProduct(id);
            return ResponseEntity.status(HttpStatus.OK).body("Deleted");
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

    }

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> getProductsByName(@RequestParam String keyword){

        List<Product> products=productService.searchProducts(keyword);
        System.out.println("Searching with"+keyword);


        return ResponseEntity.status(HttpStatus.OK).body(products);

    }

}
